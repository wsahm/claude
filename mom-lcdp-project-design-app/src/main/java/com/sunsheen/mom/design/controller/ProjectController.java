package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "项目管理")
@RestController
@RequestMapping("/projectManage")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class ProjectController {
    @Autowired
    private ProjectService projectService;

    @Operation(summary = "清空当前项目", description = "根据项目ID清空项目数据")
    @GetMapping("/clear/{projectId}")
    @Log(value = "清空项目")
    public Restful clearProject(@PathVariable("projectId") String projectId) {
        if (projectService.clearProject(projectId)) {
            return Restful.error("执行失败！功能待完善！");
        }
        return Restful.error("执行失败！");
    }
}
