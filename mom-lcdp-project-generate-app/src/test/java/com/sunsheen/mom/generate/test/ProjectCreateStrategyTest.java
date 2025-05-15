package com.sunsheen.mom.generate.test;

import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.version.common.service.RepositoryService;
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

    @Test
    public void testCreateProject() {
        createProjectStrategy.initWebhook(repositoryService, "test-page-cicd5", jenkinsProperties);
    }
}
