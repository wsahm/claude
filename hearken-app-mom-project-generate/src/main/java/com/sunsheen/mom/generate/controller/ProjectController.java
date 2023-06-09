package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectDto;
import com.sunsheen.mom.generate.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "项目管理")
@RestController
@RequestMapping("project")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Operation(summary = "创建项目")
    @PostMapping("create")
    public Restful create(@RequestParam String projectName) {
        return projectService.create(projectName);
    }

    @Operation(summary = "添加文件")
    @PostMapping("operate")
    public Restful operate(ProjectDto projectDto) {
        return projectService.operate(projectDto);
    }

    @Operation(summary = "清理工程")
    @PostMapping("clear")
    public Restful clear(@RequestParam("projectName") String projectName,
                         @RequestParam("projectType") String projectType) {
        return projectService.clear(projectName, projectType);
    }

    @Operation(summary = "编译工程")
    @PostMapping("build")
    public Restful build(@RequestParam("projectName") String projectName,
                         @RequestParam("projectType") String projectType) {
        return projectService.build(projectName, projectType);
    }

    @Operation(summary = "打包工程")
    @PostMapping("package")
    public Restful mvnPackage(@RequestParam("projectName") String projectName,
                              @RequestParam("projectType") String projectType) {
        return projectService.mvnPackage(projectName, projectType);
    }

    @Operation(summary = "打包结果下载")
    @PostMapping("package/down")
    public Restful packageDown(@RequestParam("projectName") String projectName) {
        return projectService.packageDown(projectName);
    }


}
