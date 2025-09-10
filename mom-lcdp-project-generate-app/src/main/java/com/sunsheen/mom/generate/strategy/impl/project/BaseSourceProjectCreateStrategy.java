package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.ProjectBaseSourceMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 依赖基础资源库创建工程
 */
@Service(ProjectConstants.PROJECT_MODE_DOMAIN)
public class BaseSourceProjectCreateStrategy implements CreateProjectStrategy<ProjectBaseSourceMetadata> {

    private static final Logger logger = LoggerFactory.getLogger(BaseSourceProjectCreateStrategy.class);

    private final CompileStrategy compileStrategy;

    private final ApplicationContext applicationContext;

    private final RepositoryCodeService repositoryCodeService;

    private final GlobalProperties globalProperties;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final String rootPath;

    private final NotificationService notificationService;

    private final JenkinsProperties jenkinsProperties;

    private final JenkinsViewService jenkinsViewService;

    private final PermissionTypeService permissionTypeService;

    private final GogsProperties gogsProperties;


    public BaseSourceProjectCreateStrategy(ApplicationContext applicationContext, GlobalProperties globalProperties,
                                           @Nullable RepositoryService repositoryService,
                                           @Nullable RepositoryCodeService repositoryCodeService,
                                           @Nullable JenkinsService jenkinsService,
                                           NotificationService notificationService,
                                           @Qualifier(Constants.SUFFIX_SCEN_INFO) CompileStrategy compileStrategy, JenkinsProperties jenkinsProperties,
                                           JenkinsViewService jenkinsViewService, PermissionTypeService permissionTypeService, GogsProperties gogsProperties) {

        this.applicationContext = applicationContext;
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.repositoryService = repositoryService;
        this.repositoryCodeService = repositoryCodeService;
        this.jenkinsService = jenkinsService;
        this.compileStrategy = compileStrategy;
        this.notificationService = notificationService;
        this.jenkinsProperties = jenkinsProperties;
        this.jenkinsViewService = jenkinsViewService;
        this.permissionTypeService = permissionTypeService;
        this.gogsProperties = gogsProperties;
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException {
        ProjectBaseSourceMetadata projectBaseSourceMetadata = BeanUtil.copyProperties(projectCreateDto, ProjectBaseSourceMetadata.class);
        String projectName = projectBaseSourceMetadata.getProjectName();
        // 工程工作空间
        String projectWorkPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        // 前端工程名
        String frontName = StringFactory.getProjectFrontName(projectName, projectBaseSourceMetadata.getType());
        Restful restful = projectExist(repositoryService, jenkinsService, projectWorkPath, frontName);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return restful;
        }
        // 将创建工程信息写入 ~/.business/.project文件下
        ProjectUtil.writeDotProject(rootPath, projectBaseSourceMetadata, projectName);
        projectBaseSourceMetadata.setProjectName(frontName);
        // 下载所选择的基础资源
        List<BaseSourceDownload> baseSourceDownloads = compileStrategy.downBaseSource(projectBaseSourceMetadata.getBaseSourceDtos());
        // 创建工程结构
        createDirectoriesAndFiles(applicationContext, projectWorkPath, projectBaseSourceMetadata);
        // 加载导入的场景
        compileStrategy.loadScene(baseSourceDownloads, frontName);
        //构建元数据
        compileStrategy.buildMeta(baseSourceDownloads, frontName, null);

        // 编译工程各文件的引用关系,写入 ~/.business/.oml文件下
        OmlUtil.buildOml(applicationContext, projectWorkPath, frontName);
        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, frontName, projectBaseSourceMetadata.getDescription(), gogsProperties.getIsPrivate());
        //初始化本地仓库,初始化提交
        initRepository(repositoryService, repositoryCodeService, projectWorkPath, frontName, reposDto.getCloneUrl());
        //初始化jenkins作业
        initJenkinsJob(applicationContext, jenkinsService, projectBaseSourceMetadata, reposDto.getCloneUrl(), projectCreateDto.getDeployNodes(), jenkinsProperties, jenkinsViewService);
        //添加iam权限类型
        addIam(globalProperties, permissionTypeService, rootPath, projectName, projectCreateDto.getProjectAsName());
        //消息通知
        notificationService.createProject(projectName, projectCreateDto.getProjectAsName(), projectCreateDto.getCreator());
        return Restful.builder().msg("工程目录创建成功").build();
    }

}
