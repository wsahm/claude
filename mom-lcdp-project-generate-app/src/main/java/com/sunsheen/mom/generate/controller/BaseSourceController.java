package com.sunsheen.mom.generate.controller;

import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.service.BaseSourceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "基础资源库")
@RestController
@RequestMapping("/base-source")
@CheckHealth
public class BaseSourceController {

    private final BaseSourceService baseSourceService;

    public BaseSourceController(BaseSourceService baseSourceService) {
        this.baseSourceService = baseSourceService;
    }

    @Operation(summary = "获取基础资源信息")
    @GetMapping("domain/tree")
    public Restful treeFromDomain() {
        return baseSourceService.treeFromDomain();
    }

    @Operation(summary = "获取场景信息")
    @GetMapping("scene/tree")
    public Restful treeFromScene() {
        return baseSourceService.treeFromScene();
    }


    @Operation(summary = "获取对象库数据")
    @GetMapping("object")
    public Restful findObject(ResourceLimitDto resourceLimitDto) {
        return baseSourceService.findObject(resourceLimitDto);
    }

    @Operation(summary = "获取数据对象")
    @GetMapping("data-object")
    public Restful dataObject(ResourceLimitDto resourceLimitDto) {
        return baseSourceService.dataObject(resourceLimitDto);
    }

    @Operation(summary = "获取服务库")
    @GetMapping("service")
    public Restful service(ResourceLimitDto resourceLimitDto) {
        return baseSourceService.service(resourceLimitDto);
    }

    @Operation(summary = "获取角色")
    @GetMapping("role")
    public Restful role(ResourceLimitDto resourceLimitDto) {
        return baseSourceService.role(resourceLimitDto);
    }

    @Operation(summary = "上传MAVEN坐标")
    @PutMapping("maven")
    public Restful maven(@RequestBody MavenDto mavenDto) {
        return baseSourceService.maven(mavenDto);
    }

    @Operation(summary = "获取坐标信息")
    @GetMapping("maven")
    public Restful getMaven() {
        return baseSourceService.getMaven();
    }

    @Operation(summary = "获取业务构件中的页面逻辑流")
    @GetMapping("page-flow/find")
    public Restful pageFlowList() {
        return baseSourceService.pageFlowList();
    }

    @Operation(summary = "获取所有页面逻辑流构件目录")
    @GetMapping("/page-flow-component-find")
    public Restful<?> findPageFlowComponentList() {
        return baseSourceService.pageFlowComponent();
    }

    @Operation(summary = "获取base.js")
    @GetMapping("/find-base-js")
    public Resource findBaseJs() {
        return baseSourceService.pageFlowBaseJs();
    }
}
