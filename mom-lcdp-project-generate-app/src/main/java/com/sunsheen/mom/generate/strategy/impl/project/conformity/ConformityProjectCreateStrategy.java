package com.sunsheen.mom.generate.strategy.impl.project.conformity;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.ResourceUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import com.sunsheen.mom.generate.api.ContainerApi;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.container.CreateProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.utils.*;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 创建前后端在一个仓库的工程
 */
@Service(ProjectConstants.PROJECT_MODE_CONFORMITY)
public class ConformityProjectCreateStrategy implements CreateProjectStrategy<BaseProjectMetadata> {

    private final ApplicationContext applicationContext;

    private final GlobalProperties globalProperties;

    private final NotificationService notificationService;

    private final RepositoryCodeService repositoryCodeService;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final IamApi iamApi;

    private final String rootPath;

    private final JenkinsProperties jenkinsProperties;

    private final GogsProperties gogsProperties;

    private final JenkinsViewService jenkinsViewService;

    private final ContainerApi containerApi;

    public ConformityProjectCreateStrategy(ApplicationContext applicationContext,
                                           GlobalProperties globalProperties,
                                           @Nullable RepositoryCodeService repositoryCodeService,
                                           @Nullable RepositoryService repositoryService,
                                           @Nullable JenkinsService jenkinsService,
                                           IamApi iamApi, NotificationService notificationService,
                                           JenkinsProperties jenkinsProperties, GogsProperties gogsProperties, JenkinsViewService jenkinsViewService, ContainerApi containerApi) {
        this.applicationContext = applicationContext;
        this.notificationService = notificationService;
        this.repositoryCodeService = repositoryCodeService;
        this.repositoryService = repositoryService;
        this.jenkinsService = jenkinsService;
        this.iamApi = iamApi;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.globalProperties = globalProperties;
        this.jenkinsProperties = jenkinsProperties;
        this.gogsProperties = gogsProperties;
        this.jenkinsViewService = jenkinsViewService;
        this.containerApi = containerApi;
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException {
        BaseProjectMetadata baseProjectMetadata = BeanUtil.copyProperties(projectCreateDto, BaseProjectMetadata.class);
        String projectName = baseProjectMetadata.getProjectName();

        Restful restful = projectExist(repositoryService, jenkinsService, rootPath, projectName);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return restful;
        }

        createProject(projectName, baseProjectMetadata.getProjectAsName());
        // 将创建工程信息写入 ~/.project文件下
        ProjectUtil.writeDotProject(rootPath, baseProjectMetadata, projectName);
        createProject(projectName, baseProjectMetadata.getProjectAsName());
        // 编译工程各文件的引用关系,写入 ~/工程名-front/.business/.oml文件下
        String frontName = StringFactory.getProjectFrontName(projectName);
        String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        OmlUtil.buildOml(applicationContext, workPath, frontName);

        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, projectName, baseProjectMetadata.getDescription());
        //初始化本地仓库,初始化提交
        initRepository(repositoryService, repositoryCodeService, rootPath, projectName, reposDto.getCloneUrl());
        //初始化jenkins作业
        createJenkins(projectCreateDto, reposDto.getCloneUrl());
        // 创建一个仓库的网络钩子用于提交代码后自动触发cicd
        initWebhook(repositoryService, projectName, jenkinsProperties, gogsProperties.getOrgName());

        return Restful.builder().msg("工程目录创建成功").build();
    }

    private void createJenkins(ProjectCreateDto projectCreateDto, String gitUrl) {
        CreateProjectDto dto = new CreateProjectDto();
        dto.setProjectName(projectCreateDto.getProjectName());
        dto.setProjectAsName(projectCreateDto.getProjectAsName());
        dto.setMemo(projectCreateDto.getDescription());
        dto.setGitUrl(gitUrl);

        Entity<?> entity = containerApi.createJob(dto);
        if (Entity.isError(entity)) {
            throw new DasException(entity.getMsg());
        }
    }

    private void createProject(String projectName, String projectAsName) {
        File workFile = Path.of(PathFactory.getProjectWorkPath(rootPath, projectName)).toFile();
        // 解压工程模板
        InputStream inputStream = null;
        try {
            inputStream = ResourceUtil.getResourceAsStream("classpath:template/project/project.zip");
        } catch (IOException e) {
            throw new RuntimeException("项目模板不存在");
        }
        ZipUtil.unzip(inputStream, workFile, StandardCharsets.UTF_8);
        // 找子目录的文件
        List<File> files = findChangeFiles(workFile.getAbsolutePath());
        // 替换文件中的内容
        replaceFiles(files, projectName, projectAsName, projectName);
    }

    private void replaceFiles(List<File> files, String projectName, String projectAsName, String context) {
        if (CollUtil.isEmpty(files)) {
            return;
        }
        String projectNameUpper = StrUtil.upperFirst(projectName);
        files.forEach(item -> {
            String data = FileUtil.readString(item).replace("#{projectName}", projectName)
                    .replace("#{memo}", projectAsName).replace("#{context}", context)
                    .replace("#{projectUpper}", projectNameUpper);
            FileUtil.writeString(data, item);
        });

    }

    private static List<File> findChangeFiles(String basePath) {
        List<File> files = new ArrayList<>();

        // 构建基础路径
        Path base = Paths.get(basePath);
        Path webBase = base.resolve("web");
        Path serviceBase = base.resolve("service");
        Path webSrc = webBase.resolve("src");
        Path serviceMainResources = serviceBase.resolve(Paths.get("src", "main", "resources"));
        Path serviceMainJava = serviceBase.resolve(Paths.get("src", "main", "java", "com", "sunsheen", "hearken"));

        // Web 文件
        files.add(webBase.resolve("vite.config.ts").toFile());
        files.add(webBase.resolve("package-lock.json").toFile());
        files.add(webBase.resolve("package.json").toFile());
        files.add(webBase.resolve("nginx.conf").toFile());
        files.add(webBase.resolve("README.md").toFile());
        files.add(webBase.resolve("index.html").toFile());

        // Web src 文件
        files.add(webSrc.resolve("config.ts").toFile());
        files.add(webSrc.resolve(Paths.get("system", "index.vue")).toFile());

        // Service 文件
        files.add(serviceBase.resolve("pom.xml").toFile());

        // Service Java 文件
        files.add(serviceMainJava.resolve("Application.java").toFile());

        // Service 资源文件
        files.add(serviceMainResources.resolve("application.yml").toFile());
        files.add(serviceMainResources.resolve("application-dev.yml").toFile());
        files.add(serviceMainResources.resolve("application-prod.yml").toFile());

        return files;
    }
}
