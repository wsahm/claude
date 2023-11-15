package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.resource.ResourceUtil;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateBaseSourceDto;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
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
        ProjectCreateBaseSourceDto projectCreateBaseSourceDto = new ProjectCreateBaseSourceDto();
        projectCreateBaseSourceDto.setProjectName("newtest");
        projectCreateBaseSourceDto.setDescription("11111");
        String cloneUrl = "http://git.hearker.com/wutengda/newtest.git";
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.JENKINS_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateBaseSourceDto, cloneUrl);
        jenkinsService.createJob(projectCreateBaseSourceDto.getProjectName(), template);
    }
}
