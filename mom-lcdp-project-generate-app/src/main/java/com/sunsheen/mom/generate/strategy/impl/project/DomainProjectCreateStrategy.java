package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.TreeNodeDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.impl.project.ProjectServiceImpl;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service(ProjectConstants.PROJECT_MODE_DOMAIN)
public class DomainProjectCreateStrategy implements CreateProjectStrategy<ProjectCreateDto> {

    private static final Logger logger = LoggerFactory.getLogger(DomainProjectCreateStrategy.class);

    private final ApplicationContext applicationContext;

    private final GlobalProperties globalProperties;

    private final RepositoryCodeService repositoryCodeService;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final String rootPath;

    private final BaseSourceApi baseSourceApi;

    public DomainProjectCreateStrategy(ApplicationContext applicationContext, GlobalProperties globalProperties,
                                       RepositoryService repositoryService, RepositoryCodeService repositoryCodeService,
                                       JenkinsService jenkinsService, BaseSourceApi baseSourceApi) {
        this.applicationContext = applicationContext;
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.repositoryService = repositoryService;
        this.repositoryCodeService = repositoryCodeService;
        this.jenkinsService = jenkinsService;
        this.baseSourceApi = baseSourceApi;
    }

    @Override
    public void createProject(ProjectCreateDto projectCreateDto) {
        String projectName = projectCreateDto.getProjectName();
        // 下载所选择的基础资源
        List<BaseSourceDownload> baseSourceDownloads = downBaseSource(projectCreateDto.getBaseSourceDtos());
        // 创建工程结构
        createDirectoriesAndFiles(projectCreateDto);
        // 加载导入的场景
        loadScene(baseSourceDownloads, projectName);
        // 将创建工程信息写入 ~/.business/.project文件下
        writeDotProject(rootPath, projectCreateDto);
        // 编译工程各文件的引用关系,写入 ~/.business/.oml文件下
        OmlUtil.buildOml(applicationContext, rootPath, projectName);
        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, projectName, projectCreateDto.getDescription());
        //初始化本地仓库,初始化提交
        initRepository(repositoryService, repositoryCodeService, rootPath, projectName, reposDto.getCloneUrl());
        //初始化jenkins作业
        initJenkinsJob(applicationContext, jenkinsService, projectCreateDto, reposDto.getCloneUrl());
    }

    /**
     * 创建工程结构
     */
    private void createDirectoriesAndFiles(ProjectCreateDto projectCreateDto) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.PROJECT_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.PROJECT_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto);
        TreeNodeDto projectNodeDto = JSON.parseObject(template, TreeNodeDto.class);
        createDirectoriesAndFiles(rootPath, projectNodeDto, projectCreateDto);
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
                String hpkFilePath = Paths.get(globalProperties.getBaseSourceRepository().getLocalPath(), code,
                        baseSourceDownload.getSourceVersion(), code + ProjectConstants.SUFFIX_HPK).toString();
                ZipUtil.unzip(hpkFilePath, outDir);
                moveObjectContent(outDir, code, projectName);
                moveSceneContent(outDir, code, projectName);
                // 清空目录
                FileUtil.clean(outDir);
            }
        }
    }

    private void createDirectoriesAndFiles(String absolutePath, TreeNodeDto projectNodeDto,
                                           ProjectCreateDto projectCreateDto) {
        // 创建文件夹
        absolutePath = Paths.get(absolutePath, projectNodeDto.getCode()).toString();
        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        // 创建文件
        for (TreeNodeDto.FileNode fileNode : projectNodeDto.getFiles()) {
            File file = Paths.get(absolutePath, fileNode.getCode()).toFile();
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
            InputStream inputStream = ResourceUtil
                    .getStreamSafe(ProjectConstants.TEMPLATE_CLASSPATH + fileNode.getCode());
            if (inputStream != null) {
                String template = IoUtil.read(inputStream, CharsetUtil.CHARSET_UTF_8);
                TemplateStrategy templateStrategy = applicationContext.getBean(fileNode.getCode(),
                        TemplateStrategy.class);
                template = templateStrategy.replace(template, projectCreateDto);
                FileUtil.writeString(template, file, CharsetUtil.CHARSET_UTF_8);
            }
        }
        // 递归创建子文件夹和文件
        for (TreeNodeDto childNode : projectNodeDto.getDirectories()) {
            createDirectoriesAndFiles(absolutePath, childNode, projectCreateDto);
        }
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
        Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ,
                ProjectConstants.OBJECT_DIR);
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
            File destinationFile = Paths
                    .get(globalProperties.getBaseSourceRepository().getLocalPath(), code, version, code + ".hpk")
                    .toFile();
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
