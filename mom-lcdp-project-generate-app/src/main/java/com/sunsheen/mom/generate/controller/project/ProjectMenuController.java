package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenuDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenusSaveDto;
import com.sunsheen.mom.generate.service.ProjectMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "项目菜单管理")
@RestController
@RequestMapping("project-menu")
public class ProjectMenuController {

    @Resource
    ProjectMenuService projectMenuService;

    @Operation(summary = "查询项目菜单数据")
    @GetMapping("find-menu")
    public Entity findMenu(@RequestParam("typeName") String typeName) {
        return projectMenuService.findMenu(typeName);
    }

    @Operation(summary = "保存项目菜单数据")
    @PostMapping("save-menu")
    public Entity saveMenu(@RequestBody ProjectMenusSaveDto projectMenusSaveDto) {
        return projectMenuService.saveMenu(projectMenusSaveDto);
    }
}
