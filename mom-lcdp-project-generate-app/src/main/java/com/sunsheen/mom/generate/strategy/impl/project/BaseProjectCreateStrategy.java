package com.sunsheen.mom.generate.strategy.impl.project;

import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service(ProjectConstants.PROJECT_MODE_BASE)
public class BaseProjectCreateStrategy implements CreateProjectStrategy<BaseProjectCreateDto> {

    private final ApplicationContext applicationContext;

    private final GlobalProperties globalProperties;

    private final RepositoryCodeService repositoryCodeService;

    private final RepositoryService repositoryService;

    private final JenkinsService jenkinsService;

    private final String rootPath;

    public BaseProjectCreateStrategy(ApplicationContext applicationContext, GlobalProperties globalProperties,
                                     RepositoryCodeService repositoryCodeService, RepositoryService repositoryService,
                                     JenkinsService jenkinsService) {
        this.applicationContext = applicationContext;
        this.globalProperties = globalProperties;
        this.repositoryCodeService = repositoryCodeService;
        this.repositoryService = repositoryService;
        this.jenkinsService = jenkinsService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public void createProject(BaseProjectCreateDto baseProjectCreateDto) {
        String projectName = baseProjectCreateDto.getProjectName();
        // 创建工程结构
        createDirectoriesAndFiles(applicationContext, rootPath, baseProjectCreateDto);
        // 将创建工程信息写入 ~/.business/.project文件下
        writeDotProject(rootPath, baseProjectCreateDto);
        // 编译工程各文件的引用关系,写入 ~/.business/.oml文件下
        OmlUtil.buildOml(applicationContext, rootPath, projectName);
        //初始化版本管理
        ReposDto reposDto = createRepos(repositoryService, projectName, baseProjectCreateDto.getDescription());
        //初始化本地仓库,初始化提交
        initRepository(repositoryService, repositoryCodeService, rootPath, projectName, reposDto.getCloneUrl());
        //初始化jenkins作业
        initJenkinsJob(applicationContext, jenkinsService, baseProjectCreateDto, reposDto.getCloneUrl());
    }
}
