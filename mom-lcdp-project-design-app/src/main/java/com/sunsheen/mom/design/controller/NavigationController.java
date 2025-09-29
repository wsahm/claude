package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.pojo.entity.Project;
import com.sunsheen.mom.design.repository.ProjectRepository;
import com.sunsheen.mom.design.service.NavigationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "导航管理")
@RestController
@RequestMapping("/navigation")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class NavigationController {
    @Resource
    NavigationService navigationService;
    @Resource
    ProjectRepository projectRepository;

    @Operation(summary = "获取导航树")
    @GetMapping("/get")
    @ResponseBody
    public Restful getNavigation(@RequestParam("taskId")String taskId, @RequestParam("projectId")String projectId){
        List<Node> navigation = navigationService.getNavigation("1", taskId, projectId);
        Project project = projectRepository.findByMomrcProjectId(projectId);
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id", projectId);
        result.put("code","projectcode");
        if (project != null) {
            result.put("name", project.getProjectName());
        } else {
            result.put("name", "项目1");
        }
        result.put("attachments",null);
        result.put("id","projectId");
        result.put("children",navigation);
        return Restful.builder().data(result).build();
    }
}
