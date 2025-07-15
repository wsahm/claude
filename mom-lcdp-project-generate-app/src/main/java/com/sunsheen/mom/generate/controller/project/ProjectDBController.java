package com.sunsheen.mom.generate.controller.project;


import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.dto.ProjectDBDto;
import com.sunsheen.mom.generate.service.ProjectDBService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目数据库管理
 * @author ws
 */
@Tag(name = "项目数据库管理")
@RestController
@RequestMapping("project-db")
public class ProjectDBController {
    @Resource
    private ProjectDBService projectDBService;

    @Operation(summary = "项目数据库列表")
    @GetMapping("/list")
    public Restful<List<ProjectDBDto>> list(@RequestParam("projectName") String projectName) {
        return projectDBService.list(projectName);
    }

    @Operation(summary = "获取工程选择的数据源")
    @GetMapping("/get-project-db")
    public Restful<ProjectDBDto> getProjectDB(@RequestParam("projectName")  String projectName) {
        return projectDBService.getProjectDB(projectName);
    }

    @Operation(summary = "选择数据源")
    @PostMapping("/choose-project-db/{projectName}")
    public Restful<?> chooseProjectDB(@RequestBody ProjectDBDto dto, @PathVariable("projectName") String projectName) {
        return projectDBService.chooseProjectDB(dto, projectName);
    }

    @Operation(summary = "获取全部的数据表")
    @GetMapping("/get-all-tables")
    public Restful<List<PageMetadata.TableConfig>> getAllTables(@RequestParam("projectName") String projectName) {
        return projectDBService.getAllTables(projectName);
    }
}
