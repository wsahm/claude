package com.sunsheen.mom.generate.test;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.pojo.enums.JenkinsCreateViewEnums;
import com.sunsheen.mom.devops.pojo.view.CreateViewDto;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import com.sunsheen.mom.generate.pojo.dto.recommend.ProjectSimilarityDto;
import com.sunsheen.mom.generate.service.RecommendProjectService;
import com.sunsheen.mom.generate.service.impl.project.RecommendProjectServiceImpl;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class JenkinsViewServiceTest {
    @Resource
    private JenkinsViewService jenkinsViewService;
    @Resource
    private RecommendProjectService recommendProjectService;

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

    @Test
    public void test1() {
        List<ProjectSimilarityDto> list = new ArrayList<>();
        list.add(new ProjectSimilarityDto("demo", 1.0));
        list.add(new ProjectSimilarityDto("test_base_source_upload", 2.0));
        list = list.stream().sorted((a,b) -> {
            if (a.getScore().equals(b.getScore())) {
                return 0;
            }
            return  a.getScore() - b.getScore()> 0?-1:1;
        }).limit(5).toList();
        File file = recommendProjectService.zipProjectResource(list);
    }
}
