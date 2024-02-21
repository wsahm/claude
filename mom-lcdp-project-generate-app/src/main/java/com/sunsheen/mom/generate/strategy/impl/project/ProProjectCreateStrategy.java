package com.sunsheen.mom.generate.strategy.impl.project;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.ProCreateMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.vo.ProCreateVo;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

/**
 * pro端创建工程
 */
@Service(ProjectConstants.PROJECT_MODE_PRO)
public class ProProjectCreateStrategy implements CreateProjectStrategy<ProCreateMetadata> {

    private final RepositoryService repositoryService;

    private final ApplicationContext applicationContext;

    private final JenkinsService jenkinsService;

    private final GogsProperties gogsProperties;

    public ProProjectCreateStrategy(RepositoryService repositoryService, ApplicationContext applicationContext, JenkinsService jenkinsService, GogsProperties gogsProperties) {
        this.repositoryService = repositoryService;
        this.applicationContext = applicationContext;
        this.jenkinsService = jenkinsService;
        this.gogsProperties = gogsProperties;
    }

    @Override
    public Restful createProject(ProjectCreateDto projectCreateDto) {
        ProCreateMetadata proCreateMetadata = BeanUtil.copyProperties(projectCreateDto, ProCreateMetadata.class);
        String projectName = proCreateMetadata.getProjectName();
        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, projectName, proCreateMetadata.getDescription());
        //初始化jenkins作业
        initJenkinsJob(applicationContext, jenkinsService, proCreateMetadata, reposDto.getCloneUrl());
        String cloneUrl = reposDto.getCloneUrl();
        ProCreateVo proCreateVo = new ProCreateVo();
        proCreateVo.setGitCloneUrl(cloneUrl);
        proCreateVo.setGitBaseUrl(gogsProperties.getUrl());
        proCreateVo.setGitUsername(gogsProperties.getUsername());
        proCreateVo.setGitPassword(gogsProperties.getPassword());
        return Restful.builder().msg("工程仓库创建成功").data(proCreateVo).build();
    }
}
