package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.JenkinsParamDto;
import com.sunsheen.mom.generate.service.DevopsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "ci/cd流程")
@RestController
@RequestMapping("/devops")
@CheckHealth
public class DevopsController {

    private final DevopsService devopsService;

    public DevopsController(DevopsService devopsService) {
        this.devopsService = devopsService;
    }

    @Operation(summary = "执行ci/cd作业")
    @PostMapping("build")
    public Restful build(@RequestBody JenkinsParamDto jenkinsParamDto) {
        return devopsService.build(jenkinsParamDto);
    }

    @Operation(summary = "jenkins打包成功后.调用此方法应用上线")
    @PostMapping("app/start")
    public Restful appStart(@RequestParam("projectName") String projectName, @RequestParam("appId") String appId) {
        return devopsService.appStart(projectName, appId);
    }

    @Operation(summary = "获取工程的发布状态")
    @GetMapping("state/{projectName}")
    public Restful devopsState(@PathVariable("projectName") String projectName) {
        return devopsService.devopsState(projectName);
    }

    @Operation(summary = "获取工程发布实时输出流")
    @GetMapping(value = "console", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter getJobConsole(@RequestParam("projectName") String projectName) {
        return devopsService.getJobConsole(projectName);
    }

    @Operation(summary = "获取工程构建信息")
    @GetMapping(value = "console/{projectName}/{projectNumber}")
    public Restful getJobConsoleText(@PathVariable("projectName") String projectName, @PathVariable("projectNumber") String projectNumber) {
        return devopsService.getJobConsoleText(projectName, projectNumber);
    }

}
