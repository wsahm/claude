package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.ProCreateMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProCreateVo;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

/**
 * pro端创建工程
 */
@Service(ProjectConstants.PROJECT_MODE_PRO)
public class ProProjectCreateStrategy implements CreateProjectStrategy<ProCreateMetadata> {

    private final static String COMPONENT = "component";

    private final static String MICROSERVICE = "microservice";

    private final RepositoryService repositoryService;

    private final ApplicationContext applicationContext;

    private final JenkinsService jenkinsService;

    private final GogsProperties gogsProperties;

    private final String rootPath;

    private final JenkinsProperties jenkinsProperties;

    private final JenkinsViewService jenkinsViewService;

    public ProProjectCreateStrategy(RepositoryService repositoryService,
                                    ApplicationContext applicationContext,
                                    JenkinsService jenkinsService,
                                    GogsProperties gogsProperties,
                                    @Qualifier(ProjectConstants.ROOT_PATH) String rootPath, JenkinsProperties jenkinsProperties, JenkinsViewService jenkinsViewService) {
        this.repositoryService = repositoryService;
        this.applicationContext = applicationContext;
        this.jenkinsService = jenkinsService;
        this.gogsProperties = gogsProperties;
        this.rootPath = rootPath;
        this.jenkinsProperties = jenkinsProperties;
        this.jenkinsViewService = jenkinsViewService;
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) throws RuntimeException {
        ProCreateMetadata proCreateMetadata = BeanUtil.copyProperties(projectCreateDto, ProCreateMetadata.class);
        String projectName = proCreateMetadata.getProjectName();
        // 工程工作空间
        String projectWorkPath = PathFactory.getProjectWorkPath(rootPath, projectName);
        // 前端工程名
        String frontName = StringFactory.getProjectFrontName(projectName, projectCreateDto.getType());
        Restful restful = projectExist(repositoryService, jenkinsService, projectWorkPath, frontName);
        if (restful.getCode() == Restful.CODE_ERROR) {
            return restful;
        }
        proCreateMetadata.setProjectName(frontName);
        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, frontName, proCreateMetadata.getDescription(), gogsProperties.getIsPrivate());
        //初始化jenkins作业
        initJenkinsJob(applicationContext, jenkinsService, proCreateMetadata, reposDto.getCloneUrl(), projectCreateDto.getDeployNodes(), jenkinsProperties, jenkinsViewService);
        String cloneUrl = reposDto.getCloneUrl();
        ProCreateVo proCreateVo = new ProCreateVo();
        proCreateVo.setGitCloneUrl(cloneUrl);
        proCreateVo.setGitBaseUrl(gogsProperties.getUrl());
        proCreateVo.setGitUsername(gogsProperties.getUsername());
        proCreateVo.setGitPassword(gogsProperties.getPassword());
        return Restful.builder().msg("工程仓库创建成功").data(proCreateVo).build();
    }

    @Override
    public void initJenkinsJob(ApplicationContext applicationContext, JenkinsService jenkinsService, ProCreateMetadata projectCreateDto, String cloneUrl, String deployNodes, JenkinsProperties jenkinsProperties, JenkinsViewService jenkinsViewService) {
        String beanName = ProjectConstants.JENKINS_XML;
        String path = ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_XML;
        if (COMPONENT.equals(projectCreateDto.getType())) {
            path = ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_COMPONENT_XML;
            beanName = ProjectConstants.JENKINS_COMPONENT_XML;
        } else if (MICROSERVICE.equals(projectCreateDto.getType())) {
            path = ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_XML;
            beanName = ProjectConstants.JENKINS_XML;
        }
        String template = ResourceUtil.readUtf8Str(path);
        TemplateStrategy templateStrategy = applicationContext.getBean(beanName, TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto, cloneUrl, deployNodes);
        jenkinsService.createJob(projectCreateDto.getProjectName(), template);
    }
}
