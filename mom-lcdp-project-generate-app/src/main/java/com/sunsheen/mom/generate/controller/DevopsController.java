package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.DasApi;
import com.sunsheen.mom.generate.service.DevopsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@Tag(name = "ci/cd流程")
@RestController
@RequestMapping("/devops")
public class DevopsController {

    private final DevopsService devopsService;

    private final DasApi dasApi;

    public DevopsController(DevopsService devopsService, DasApi dasApi) {
        this.devopsService = devopsService;
        this.dasApi = dasApi;
    }

    @Operation(summary = "执行ci/cd作业")
    @PostMapping("build")
    public Restful build(@RequestParam("projectName") String projectName) {
        return devopsService.build(projectName);
    }

    @Operation(summary = "回调方法,用于jenkins执行完成后回调通知")
    @PostMapping("hooks")
    public Restful delSignal(@RequestParam("projectName") String projectName, @RequestParam("appId") String appId) {
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        formData.add("appId", appId);
        dasApi.stop(formData);
        dasApi.start(formData);
        return devopsService.delSignal(projectName, appId);
    }

    @Operation(summary = "获取工程的发布状态")
    @GetMapping("hooks/{projectName}")
    public Restful getSignal(@PathVariable("projectName") String projectName) {
        return devopsService.getSignal(projectName);
    }
}
