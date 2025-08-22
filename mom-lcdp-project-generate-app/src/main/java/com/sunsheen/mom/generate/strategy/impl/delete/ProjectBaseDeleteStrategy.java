package com.sunsheen.mom.generate.strategy.impl.delete;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.api.RegistryApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.project.ResourceOperateDto;
import com.sunsheen.mom.generate.pojo.enums.ProjectTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.ResourceOperateEnums;
import com.sunsheen.mom.generate.pojo.event.ResourceOperateEvent;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.NotificationService;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.ProjectDeleteStrategy;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.URI;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

/**
 * mom平台项目删除
 */
@Slf4j
@Component(value = ProjectConstants.DELETE_BASE_STRATEGY)
public class ProjectBaseDeleteStrategy implements ProjectDeleteStrategy {
    private final String rootPath;
    private final GlobalProperties globalProperties;
    private final IamApi iamApi;
    private final JenkinsService jenkinsService;
    private final RepositoryService repositoryService;
    private final GogsProperties gogsProperties;
    private final RegistryApi registryApi;
    private final NotificationService notificationService;
    private final ApplicationContext applicationContext;

    public ProjectBaseDeleteStrategy(GlobalProperties globalProperties, IamApi iamApi,
                                     JenkinsService jenkinsService, RepositoryService repositoryService,
                                     GogsProperties gogsProperties, RegistryApi registryApi,
                                     NotificationService notificationService, ApplicationContext applicationContext) {
        this.rootPath = globalProperties.getProject().getRootPath();
        this.globalProperties = globalProperties;
        this.iamApi = iamApi;
        this.jenkinsService = jenkinsService;
        this.repositoryService = repositoryService;
        this.gogsProperties = gogsProperties;
        this.registryApi = registryApi;
        this.notificationService = notificationService;
        this.applicationContext = applicationContext;
    }

    @Override
    public void run(String projectName, String creator) {
        File project = Paths.get(PathFactory.getProjectWorkPath(rootPath, projectName)).toFile();
        if (!project.exists()) {
            throw new DasException("工作空间[" + projectName + "]不存在!");
        }
        String nowDateProjectName = projectName + "_"
                + DateUtil.format(DateUtil.date(), DatePattern.PURE_DATETIME_FORMAT);
        File recycleBin = Paths.get(globalProperties.getProject().getRecycleBin(), nowDateProjectName).toFile();

        try {
            // 加删除通知
            ResourceOperateDto resourceOperateDto = ResourceOperateDto.builder()
                    .projectName(projectName).resourceCode(projectName)
                    .operate(ResourceOperateEnums.DELETE).build();
            applicationContext.publishEvent(new ResourceOperateEvent(this, resourceOperateDto, "project"));
        } catch (Exception e) {
            log.warn("删除权限类型异常,{}", e.getMessage());
        }
        String frontName = StringFactory.getProjectFrontName(projectName);
        String backendName = StringFactory.getProjectBackendName(projectName);

        if (ObjectUtil.isNotEmpty(jenkinsService)) {
            Restful<Boolean> restful = jenkinsService.isJobExist(frontName);
            if (restful.getData()) {
                jenkinsService.delJob(frontName);
            }
            // 删除后端jenkins
            restful = jenkinsService.isJobExist(backendName);
            if (restful.getData()) {
                jenkinsService.delJob(backendName);
                log.info("Jenkins[{}]删除成功!", projectName);
            }
        }
        if (ObjectUtil.isNotEmpty(repositoryService)) {
            try {
                Restful<Boolean> result = repositoryService.isReposExistInOrg(frontName, gogsProperties.getOrgName());
                if (result.getData()) {
                    repositoryService.delOrgRepos(frontName, gogsProperties.getOrgName());
                }
                result = repositoryService.isReposExistInOrg(backendName, gogsProperties.getOrgName());
                if (result.getData()) {
                    // 删除仓库时等待创建线程结束
                    CreateProjectStrategy.EXECUTOR.awaitTermination(5, TimeUnit.MINUTES);
                    repositoryService.delOrgRepos(backendName, gogsProperties.getOrgName());
                    log.info("代码仓库[{}]删除成功!", projectName);
                }
            }catch (Exception e) {
                log.warn("删除代码仓库异常,{}", e.getMessage());
            }

        }
        try {
            // 下线hkdas上的应用
            registryApi.appStopByAppCode(frontName);
            registryApi.appStopByAppCode(backendName);
            // 删除应用
            registryApi.delAppByAppCode(frontName);
            registryApi.delAppByAppCode(backendName);
        }catch (Exception e) {
            log.error("下线应用失败，请手动在HKDAS下线");
        }


        try {
            notificationService.deleteProject(projectName, creator);
        } catch (Exception e) {
            log.warn("删除通知异常,{}", e.getMessage());
        }

        // 做逻辑删除,执行挪移操作.
        FileUtil.move(project, recycleBin, true);
        log.info("工作空间[{}]删除成功!", projectName);
    }
}
