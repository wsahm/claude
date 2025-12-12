package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

/**
 * 创建基础工程
 */
@Service(ProjectConstants.PROJECT_MODE_BASE)
public class BaseProjectCreateStrategy implements CreateProjectStrategy<BaseProjectMetadata> {

    private final ApplicationContext applicationContext;

    private final GlobalProperties globalProperties;

    private final NotificationService notificationService;

    private final RepositoryCodeService repositoryCodeService;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final String rootPath;

    private final JenkinsProperties jenkinsProperties;

    private final GogsProperties gogsProperties;

    private final JenkinsViewService jenkinsViewService;

    public BaseProjectCreateStrategy(ApplicationContext applicationContext,
                                     GlobalProperties globalProperties,
                                     @Nullable RepositoryCodeService repositoryCodeService,
                                     @Nullable RepositoryService repositoryService,
                                     @Nullable JenkinsService jenkinsService, NotificationService notificationService,
                                     JenkinsProperties jenkinsProperties, GogsProperties gogsProperties, JenkinsViewService jenkinsViewService) {
        this.applicationContext = applicationContext;
        this.notificationService = notificationService;
        this.repositoryCodeService = repositoryCodeService;
        this.repositoryService = repositoryService;
        this.jenkinsService = jenkinsService;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.globalProperties = globalProperties;
        this.jenkinsProperties = jenkinsProperties;
        this.gogsProperties = gogsProperties;
        this.jenkinsViewService = jenkinsViewService;
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException {
        BaseProjectMetadata baseProjectMetadata = BeanUtil.copyProperties(projectCreateDto, BaseProjectMetadata.class);
        String projectName = baseProjectMetadata.getProjectName();
        // 工程工作空间
        String projectWorkPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        // 前端工程名
        String frontName = StringFactory.getProjectFrontName(projectName, baseProjectMetadata.getType());
        Restful restful = projectExist(repositoryService, jenkinsService, projectWorkPath, frontName);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return restful;
        }
        // 将创建工程信息写入 ~/.project文件下
        ProjectUtil.writeDotProject(rootPath, baseProjectMetadata, projectName);
        baseProjectMetadata.setProjectName(frontName);
        try {
            // 创建工程结构
            createDirectoriesAndFiles(applicationContext, projectWorkPath, baseProjectMetadata);
            // 编译工程各文件的引用关系,写入 ~/工程名-front/.business/.oml文件下
            OmlUtil.buildOml(applicationContext, projectWorkPath, frontName);
        }catch (Exception e) {
            return Restful.error("初始化工程前端目录失败:"+ e.getMessage());
        }
        ReposDto reposDto = null;
        try {
            //初始化版本管理
            reposDto = createRepos(repositoryService, frontName, baseProjectMetadata.getDescription(), gogsProperties.getIsPrivate());
            //初始化本地仓库,初始化提交
            initRepository(repositoryService, repositoryCodeService, projectWorkPath, frontName, reposDto.getCloneUrl());
        }catch (Exception e) {
            return Restful.error("初始化工程前端仓库失败:"+ e.getMessage());
        }
        try {
            //初始化jenkins作业
            initJenkinsJob(applicationContext, jenkinsService, baseProjectMetadata, reposDto.getCloneUrl(),
                    projectCreateDto.getDeployNodes(), jenkinsProperties, jenkinsViewService);
            // 创建一个仓库的网络钩子用于提交代码后自动触发cicd
            initWebhook(repositoryService, frontName, jenkinsProperties, gogsProperties.getOrgName());
        }catch (Exception e) {
            return Restful.error("初始化工程前端Jenkins作业失败:"+ e.getMessage());
        }
        //添加iam权限类型
        //addIam(globalProperties, iamApi, rootPath, projectName, projectCreateDto.getProjectAsName());
        //通知消息中心
        //notificationService.createProject(projectName, projectCreateDto.getProjectAsName(), projectCreateDto.getCreator());

        // 创建工程成功后，创建工程对应的后端工程
        CreateProjectStrategy createProjectStrategy = applicationContext.getBean(ProjectConstants.PROJECT_BACKEND_MODE_BASE,
                CreateProjectStrategy.class);
        Restful createBackEndResult = createProjectStrategy.createProject(projectCreateDto);
        if (createBackEndResult.getCode() == Restful.CODE_ERROR) {
            return createBackEndResult;
        }

        return Restful.builder().msg("工程目录创建成功").build();

    }
}
