package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.ProjectBaseSourceMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.utils.FileUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * 依赖基础资源库创建工程
 */
@Service(ProjectConstants.PROJECT_MODE_DOMAIN)
public class BaseSourceProjectCreateStrategy implements CreateProjectStrategy<ProjectBaseSourceMetadata> {

    private static final Logger logger = LoggerFactory.getLogger(BaseSourceProjectCreateStrategy.class);

    private final CompileStrategy compileStrategy;

    private final ApplicationContext applicationContext;

    private final GlobalProperties globalProperties;

    private final RepositoryCodeService repositoryCodeService;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final String rootPath;

    private final IamApi iamApi;

    private final BaseSourceApi baseSourceApi;

    public BaseSourceProjectCreateStrategy(ApplicationContext applicationContext, GlobalProperties globalProperties,
                                           RepositoryService repositoryService, RepositoryCodeService repositoryCodeService,
                                           JenkinsService jenkinsService, BaseSourceApi baseSourceApi, IamApi iamApi,
                                           @Qualifier(ProjectConstants.SUFFIX_SCEN_INFO) CompileStrategy compileStrategy) {

        this.applicationContext = applicationContext;
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.repositoryService = repositoryService;
        this.repositoryCodeService = repositoryCodeService;
        this.jenkinsService = jenkinsService;
        this.baseSourceApi = baseSourceApi;
        this.iamApi = iamApi;
        this.compileStrategy = compileStrategy;
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException {
        ProjectBaseSourceMetadata projectBaseSourceMetadata = BeanUtil.copyProperties(projectCreateDto, ProjectBaseSourceMetadata.class);
        String projectName = projectBaseSourceMetadata.getProjectName();
        // 下载所选择的基础资源
//        List<BaseSourceDownload> baseSourceDownloads = downBaseSource(projectBaseSourceMetadata.getBaseSourceDtos());
        List<BaseSourceDownload> baseSourceDownloads = compileStrategy.downBaseSource(projectBaseSourceMetadata.getBaseSourceDtos());
        // 创建工程结构
        createDirectoriesAndFiles(applicationContext, rootPath, projectBaseSourceMetadata);
        // 加载导入的场景
        compileStrategy.loadScene(baseSourceDownloads, projectName);
        // 将创建工程信息写入 ~/.business/.project文件下
        ProjectUtil.writeDotProject(rootPath, projectBaseSourceMetadata);
        // 编译工程各文件的引用关系,写入 ~/.business/.oml文件下
        OmlUtil.buildOml(applicationContext, rootPath, projectName);
        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, projectName, projectBaseSourceMetadata.getDescription());
        //初始化本地仓库,初始化提交
        initRepository(repositoryService, repositoryCodeService, rootPath, projectName, reposDto.getCloneUrl());
        //初始化jenkins作业
        initJenkinsJob(applicationContext, jenkinsService, projectBaseSourceMetadata, reposDto.getCloneUrl());
        //添加iam权限类型
        addIam(iamApi, projectName, projectCreateDto.getProjectAsName());
        return Restful.builder().msg("工程目录创建成功").build();
    }


    /**
     * 加载场景
     */
    private void loadScene(List<BaseSourceDownload> baseSourceDownloads, String projectName) {
        String outDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR).toString();
        for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
            if (ProjectConstants.SCENE.equals(baseSourceDownload.getSourceType())) {
                String code = baseSourceDownload.getSourceCode();
                // 解压场景hpk
                String hpkFilePath = Paths.get(globalProperties.getBaseSource().getLocalPath(), code, baseSourceDownload.getSourceVersion(), code + ProjectConstants.SUFFIX_HPK).toString();
                ZipUtil.unzip(hpkFilePath, Paths.get(outDir, code).toString());
                moveObjectContent(outDir, code, projectName);
                moveSceneContent(outDir, code, projectName);
                //处理域信息
                loadDomainInfo(outDir, code, projectName);
                // 清空目录
                FileUtil.clean(outDir);
            }
        }
    }

    /**
     * 处理域信息
     */
    private void loadDomainInfo(String tmpPath, String sceneName, String projectName) {
        Path tmpDomain = Paths.get(tmpPath, sceneName, ProjectConstants.DOMAIN_FILENAME);
        Path bizDomain = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH);
        Map<String, DomainMetadata> tmpMap = FileUtil.readJsonToMap(tmpDomain, DomainMetadata.class);
        Map<String, DomainMetadata> bizMap = FileUtil.readJsonToMap(bizDomain, DomainMetadata.class);
        bizMap.putAll(tmpMap);
        FileUtil.writeString(bizMap, bizDomain);
    }

    /**
     * 移动场景文件
     */
    private void moveSceneContent(String tmpPath, String sceneName, String projectName) {
        String scenePath = Paths.get(tmpPath, sceneName).toString();
        Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ);
        File[] files = FileUtil.ls(scenePath);
        for (File file : files) {
            if (file.isDirectory() && file.getName().startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                // 移动场景目录
                FileUtil.move(file.toPath(), target, false);
            }
        }
    }

    /**
     * 移动对象文件
     */
    private void moveObjectContent(String tmpPath, String sceneName, String projectName) {
        Path src = Paths.get(tmpPath, sceneName, ProjectConstants.OBJECT_DIR);
        if (!FileUtil.exist(src.toFile())) {
            return;
        }
        Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ, ProjectConstants.OBJECT_DIR);
        // 移动对象目录
        FileUtil.moveContent(src, target, false);
    }

    /**
     * 下载基础资源
     *
     * @param baseSourceDownloads
     * @return
     */
    private List<BaseSourceDownload> downBaseSource(List<BaseSourceDownload> baseSourceDownloads) {
        for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
            String type = baseSourceDownload.getSourceType();
            String version = baseSourceDownload.getSourceVersion();
            String code = baseSourceDownload.getSourceCode();
            File destinationFile = Paths.get(globalProperties.getBaseSource().getLocalPath(), code, version, code + ".hpk").toFile();
            if (!destinationFile.exists()) {
                // 资源不存在再去下载
                String id = baseSourceDownload.getId();
                Resource resource = baseSourceApi.downloadFile(type, id);
                if (resource != null && resource.exists()) {
                    try (InputStream inputStream = resource.getInputStream()) {
                        FileUtil.writeFromStream(inputStream, destinationFile);
                        baseSourceDownload.setDownSuccess(true);
                    } catch (IOException e) {
                        baseSourceDownload.setDownSuccess(false);
                    }
                } else {
                    baseSourceDownload.setDownSuccess(false);
                }
            }
        }
        return baseSourceDownloads;
    }

}
