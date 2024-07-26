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

    @Operation(summary = "图片上传接口,传入一个文件得到一个“filekey”用于下载")
    @GetMapping("/default-info")
    public Restful getDefaultInfo() {
        return systemService.getDefaultInfo();
    }
}
