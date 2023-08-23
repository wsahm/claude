package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.LifecycleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "工程生命周期管理")
@RestController
@RequestMapping("Lifecycle")
public class LifecycleController {

    private final LifecycleService lifecycleService;

    public LifecycleController(LifecycleService lifecycleService) {
        this.lifecycleService = lifecycleService;
    }


    @Operation(summary = "清理工程")
    @PostMapping("clear")
    public Restful clear(@RequestParam("projectName") String projectName,
                         @RequestParam("projectType") String projectType) {
        return lifecycleService.clear(projectName, projectType);
    }

    @Operation(summary = "编译工程")
    @PostMapping("build")
    public Restful build(@RequestParam("projectName") String projectName,
                         @RequestParam("projectType") String projectType) {
        return lifecycleService.build(projectName, projectType);
    }

    @Operation(summary = "打包工程")
    @PostMapping("package")
    public Restful mvnPackage(@RequestParam("projectName") String projectName,
                              @RequestParam("projectType") String projectType) {
        return lifecycleService.mvnPackage(projectName, projectType);
    }

    @Operation(summary = "打包结果下载,暂未实现")
    @PostMapping("package/down")
    public Restful packageDown(@RequestParam("projectName") String projectName) {
        return lifecycleService.packageDown(projectName);
    }
}
