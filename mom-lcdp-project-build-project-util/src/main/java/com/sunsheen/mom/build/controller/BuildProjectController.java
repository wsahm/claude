package com.sunsheen.mom.buildutil.controller;

import com.sunsheen.mom.buildutil.pojo.dto.BuildProjectCreateDto;
import com.sunsheen.mom.buildutil.pojo.dto.BuildProjectLimitDto;
import com.sunsheen.mom.buildutil.pojo.dto.ProjectDto;
import com.sunsheen.mom.buildutil.service.BuildProjectService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "构建工具项目管理")
@RestController
@RequestMapping("/build-project")
public class BuildProjectController {
    @Resource
    private BuildProjectService buildProjectService;

    @Operation(summary = "获取项目列表")
    @GetMapping("/list")
    public Restful<List<ProjectDto>> list(BuildProjectLimitDto params) {
        List<ProjectDto> list = buildProjectService.list(params);
        return Restful.okWithData(list);
    }

    @Operation(summary = "删除项目")
    @DeleteMapping("/delete")
    public Restful<?> delete(@RequestParam("projectName") String projectName) {
        buildProjectService.delete(projectName);
        return Restful.ok("删除成功");
    }

    @Operation(summary = "新增项目")
    @PostMapping("/create")
    public Restful<?> create(BuildProjectCreateDto dto) {
        buildProjectService.create(dto);
        return Restful.ok("新增成功");
    }
}
