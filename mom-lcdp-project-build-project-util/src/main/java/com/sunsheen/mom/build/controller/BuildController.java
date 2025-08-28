package com.sunsheen.mom.buildutil.controller;

import com.sunsheen.mom.buildutil.service.BuildService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "构建操作")
@RestController
@RequestMapping("/build")
public class BuildController {
    @Resource
    private BuildService buildService;

    @Operation(summary = "清理项目")
    @GetMapping("/clean")
    public SseEmitter clean(@RequestParam("projectName") String projectName, @RequestParam("type") String type) {
        return buildService.clean(projectName, type);
    }

    @Operation(summary = "打包项目")
    @GetMapping("/package")
    public SseEmitter packageProject(@RequestParam("projectName") String projectName, @RequestParam("type") String type) {
        return buildService.packageProject(projectName, type);
    }

    @Operation(summary = "编译项目")
    @GetMapping("compile")
    public SseEmitter compile(@RequestParam("projectName") String projectName, @RequestParam("type") String type) {
        return buildService.compile(projectName, type);
    }

    @Operation(summary = "推送项目")
    @GetMapping("push")
    public Restful<?> push(@RequestParam("projectName") String projectName, @RequestParam("type") String type) {
        buildService.push(projectName, type);
        return Restful.ok("推送成功");
    }
}
