package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.DevopsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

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

    @Operation(summary = "回调方法,用于jenkins执行完成后回调通知,包含应用的上下线")
    @PostMapping("hooks")
    public Restful delSignal(@RequestParam("projectName") String projectName, @RequestParam("appId") String appId) {
        return devopsService.delSignal(projectName, appId);
    }

    @Operation(summary = "获取工程的发布状态")
    @GetMapping("hooks/{projectName}")
    public Restful getSignal(@PathVariable("projectName") String projectName) {
        return devopsService.getSignal(projectName);
    }

    @Operation(summary = "清楚发布状态,不包含应用上下线,用来对于ci/cd失败的项目,清除应用发布状态")
    @DeleteMapping("hooks/{projectName}")
    public Restful clearSignal(@PathVariable("projectName") String projectName) {
        return devopsService.clearSignal(projectName);
    }

    @Operation(summary = "获取工程的发布状态")
    @GetMapping(value = "console", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter getJobConsole(@RequestParam String projectName) {
        return devopsService.getJobConsole(projectName);
    }

}
