package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenusSaveDto;
import com.sunsheen.mom.generate.service.ProjectMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;


@Tag(name = "项目菜单管理")
@RestController
@RequestMapping("project-menu")
public class ProjectMenuController {

    @Resource
    ProjectMenuService projectMenuService;

    @Operation(summary = "查询项目菜单数据")
    @GetMapping("find-menu")
    @NotFilterXss
    public Restful<?> findMenu(@RequestParam("typeName") String typeName) {
        return projectMenuService.findMenu(typeName);
    }

    @Operation(summary = "保存项目菜单数据")
    @PostMapping("save-menu")
    @NotFilterXss
    public Restful<String> saveMenu(@RequestBody ProjectMenusSaveDto projectMenusSaveDto) {
        return projectMenuService.saveMenu(projectMenusSaveDto);
    }
    
    @Operation(summary = "获取项目导航菜单")
    @GetMapping("get-navigation")
    @NotFilterXss
    public Restful<?> getNavigation(@RequestParam("projectName") String projectName, HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Credentials", "true");
        return projectMenuService.getNavigation(projectName);
    }
}
