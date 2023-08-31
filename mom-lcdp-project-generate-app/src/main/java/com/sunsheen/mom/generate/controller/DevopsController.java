package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.DevopsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "ci/cd流程")
@RestController
@RequestMapping("/devops")
public class DevopsController {

    private final DevopsService devopsService;

    public DevopsController(DevopsService devopsService) {
        this.devopsService = devopsService;
    }

    @Operation(summary = "执行ci/cd作业")
    @PostMapping("build")
    public Restful build(@RequestParam("projectName") String projectName) {
        return devopsService.build(projectName);
    }

    @Operation(summary = "回调方法,用于jenkins执行完成后回调通知")
    @PostMapping("hooks")
    public Restful hooks(@RequestParam("projectName") String projectName) {
        return devopsService.build(projectName);
    }
}
