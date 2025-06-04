package com.sunsheen.mom.generate.test;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.pojo.enums.JenkinsCreateViewEnums;
import com.sunsheen.mom.devops.pojo.view.CreateViewDto;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class JenkinsViewServiceTest {
    @Resource
    private JenkinsViewService jenkinsViewService;

    @Test
    public void testIsExistView() {
        Restful<Boolean> restful = jenkinsViewService.isExistView("test");
        System.out.println(restful);
    }

    @Test
    public void testCreateView() {
        Restful<?> restful = jenkinsViewService.createView(new CreateViewDto("test", JenkinsCreateViewEnums.LIST_VIEW));
        System.out.println(restful);
    }

    @Test
    public void testDeleteView() {
        Restful<?> restful = jenkinsViewService.deleteView("test");
        System.out.println(restful);
    }

    @Test
    public void testCreateViewJob() {
        Restful<?> restful = jenkinsViewService.createJob("test-view-02", FileUtil.readString("E:\\sx\\code\\mom-workspace\\jenkins.xml"), "test");
    }
}
