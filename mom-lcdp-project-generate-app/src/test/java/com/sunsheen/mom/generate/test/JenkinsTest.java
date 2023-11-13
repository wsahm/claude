package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.resource.ResourceUtil;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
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
        ProjectCreateDto projectCreateDto = new ProjectCreateDto();
        projectCreateDto.setProjectName("newtest");
        projectCreateDto.setDescription("11111");
        String cloneUrl = "http://git.hearker.com/wutengda/newtest.git";
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.JENKINS_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.JENKINS_JSON,
                TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto, cloneUrl);
        jenkinsService.createJob(projectCreateDto.getProjectName(), template);
    }
}
