package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.SystemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "系统信息管理")
@RestController
@RequestMapping("system")
public class SystemController {

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    @Operation(summary = "获取系统配置信息")
    @GetMapping("/default-info")
    public Restful getDefaultInfo() {
        return systemService.getDefaultInfo();
    }
    
    @Operation(summary = "获取MOM导航信息信息")
    @GetMapping("navigation")
    public Restful<?> navigation() {
    	return systemService.navigation("admin");
    }
}
