package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.resource.ResourceUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.ProjectBaseSourceMetadata;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
public class JenkinsTest {

    @Autowired
    public JenkinsService jenkinsService;

    @Autowired
    public ApplicationContext applicationContext;


    @Test
    public void createProject() {
        ProjectBaseSourceMetadata projectBaseSourceMetadata = new ProjectBaseSourceMetadata();
        projectBaseSourceMetadata.setProjectName("newtest");
        projectBaseSourceMetadata.setDescription("11111");
        String cloneUrl = "http://git.hearker.com/wutengda/newtest.git";
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_XML);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.JENKINS_XML,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectBaseSourceMetadata, cloneUrl);
        jenkinsService.createJob(projectBaseSourceMetadata.getProjectName(), template);
    }

    @Test
    public void getLastSuccessfulBuild() {
        Restful<?> running = jenkinsService.getLastBuild("demo-front");
    }

    @Test
    public void test() {
        ProjectUtil.createFromDeviseProjectData("E:\\sx\\code\\mom-workspace\\mom_project_workspace", "test", "E:\\sx\\code\\mom-workspace\\mom_project_workspace\\tmp\\test");

    }
}
