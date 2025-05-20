package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.TreeNodeDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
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

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * 创建基础工程
 */
@Service(ProjectConstants.PROJECT_BACKEND_MODE_BASE)
public class BaseProjectBackendCreateStrategy implements CreateProjectBackendStrategy<BaseProjectMetadata> {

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

    public BaseProjectBackendCreateStrategy(ApplicationContext applicationContext,
                                            GlobalProperties globalProperties,
                                            @Nullable RepositoryCodeService repositoryCodeService,
                                            @Nullable RepositoryService repositoryService,
                                            @Nullable JenkinsService jenkinsService,
                                            IamApi iamApi, NotificationService notificationService,
                                            JenkinsProperties jenkinsProperties, GogsProperties gogsProperties) {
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
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException {
        BaseProjectMetadata baseProjectMetadata = BeanUtil.copyProperties(projectCreateDto, BaseProjectMetadata.class);
        String projectName = baseProjectMetadata.getProjectName();
        // 工程工作空间
        String projectWorkPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        // 前端工程名
        String backendName = StringFactory.getProjectBackendName(projectName);
        Restful restful = projectExist(repositoryService, jenkinsService, projectWorkPath, backendName);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return restful;
        }
        // 将创建工程信息写入 ~/.business/.project文件下
        ProjectUtil.writeDotProject(rootPath, baseProjectMetadata, projectName);
        baseProjectMetadata.setProjectName(backendName);
        // 创建工程结构
        createDirectoriesAndFiles(applicationContext, projectWorkPath, baseProjectMetadata);
        // 编译工程各文件的引用关系,写入 ~/.business/.oml文件下
        OmlUtil.buildOml(applicationContext, projectWorkPath, backendName);
        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, backendName, baseProjectMetadata.getDescription());
        //初始化本地仓库,初始化提交
        initRepository(repositoryService, repositoryCodeService, projectWorkPath, backendName, reposDto.getCloneUrl());
        //初始化jenkins作业
        initJenkinsJob(applicationContext, jenkinsService, baseProjectMetadata, reposDto.getCloneUrl(), projectCreateDto.getDeployNodes());
        // 创建一个仓库的网络钩子用于提交代码后自动触发cicd
        initWebhook(repositoryService, backendName, jenkinsProperties, gogsProperties.getOrgName());
        //添加iam权限类型
//        addIam(globalProperties, iamApi, rootPath, projectName, projectCreateDto.getProjectAsName());
        //通知消息中心
//        notificationService.createProject(projectName, projectCreateDto.getProjectAsName(), projectCreateDto.getCreator());
        return Restful.builder().msg("工程目录创建成功").build();

    }
}
