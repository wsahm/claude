package com.sunsheen.mom.generate.test;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.version.common.pojo.GogsCreateReposPo;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.common.service.RepositoryService;
import com.sunsheen.mom.version.gogs.api.GogsApi;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ProjectCreateStrategyTest {
    @Resource(name = "base")
    private CreateProjectStrategy createProjectStrategy;
    @Resource
    private RepositoryService repositoryService;
    @Resource
    private JenkinsProperties jenkinsProperties;

    @Resource
    private GogsApi gogsApi;

    @Resource
    private RepositoryCodeService repositoryCodeService;

    @Test
    public void testCreateProject() {
        createProjectStrategy.initWebhook(repositoryService, "test-page-cicd5", jenkinsProperties, "");
    }

    @Test
    public void gogsApiTest() {
        GogsCreateReposPo gogsCreateReposPo = new GogsCreateReposPo("test", "");
        gogsCreateReposPo.setPrivate(true);
        gogsApi.createRepos("fdba02b52c7e29ed62a67a9f29403b93a79142dc", "mom-lcdp-project", JSON.toJSONString(gogsCreateReposPo));
    }

    @Test
    public void repositoryService() {
        repositoryCodeService.pullEnforceConflictResolution("E:\\sx\\code\\mom-workspace\\mom_backend_workspace\\demo-backend", "demo-backend");
    }
}
