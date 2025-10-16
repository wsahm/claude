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
    @PostMapping("build/{jobName}")
    public Restful build(@PathVariable("jobName") String jobName) {
        return devopsService.build(jobName);
    }
    
    @Operation(summary = "执行ci/cd作业")
    @PostMapping("build")
    public Restful build(@RequestBody JenkinsParamDto jenkinsParamDto) {
        return devopsService.build(jenkinsParamDto);
    }
//
//    @Operation(summary = "jenkins打包成功后.调用此方法应用上线")
//    @PostMapping("app/start")
//    public Restful appStart(@RequestParam("projectName") String projectName, @RequestParam("appId") String appId) {
//        return devopsService.appStart(projectName, appId);
//    }
//
//    @Operation(summary = "获取工程的发布状态")
//    @GetMapping("state/{projectName}")
//    public Restful devopsState(@PathVariable("projectName") String projectName) {
//        return devopsService.devopsState(projectName);
//    }
//
    @Operation(summary = "获取工程发布实时输出流")
    @GetMapping(value = "console", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter getJobConsole(@RequestParam("projectName") String projectName,
                                    @RequestParam("type") Integer type) {
        return devopsService.getJobConsole(projectName, type);
    }
//
    @Operation(summary = "获取工程构建信息")
    @GetMapping(value = "console/{projectName}/{projectNumber}")
    public Restful getJobConsoleText(@PathVariable("projectName") String projectName,
                                     @PathVariable("projectNumber") String projectNumber,
                                     @RequestParam("type") Integer type) {
        return devopsService.getJobConsoleText(projectName, projectNumber, type);
    }
//    
//    @Operation(summary = "获取所有作业")
//    @GetMapping("job/all")
//    public Restful<?> getAllJob() {
//    	return devopsService.getAllJob();
//    }
//    
//    @Operation(summary = "获取指定作业")
//    @GetMapping("job/find/{name}")
//    public Restful<?> findJob(@PathVariable("name") String name) {
//    	return devopsService.findJob(name);
//    }
//    
//    @Operation(summary = "获取指定作业某次详情")
//    @GetMapping("job/find/{name}/{number}")
//    public Restful<?> findJob(@PathVariable("name") String name, @PathVariable("number") String number) {
//    	return devopsService.findJob(name, number);
//    }
//    
//    @Operation(summary = "复制指定作业")
//    @PostMapping("job/copy/{name}/{dstName}")
//    public Restful<?> copyJob(@PathVariable("name") String name, @PathVariable("dstName") String dstName) {
//    	return devopsService.copyJob(name, dstName);
//    }
//    
//    @Operation(summary = "获取指定作业配置")
//    @GetMapping("job/config/{name}")
//    public Restful<?> findJobConfig(@PathVariable("name") String name) {
//    	return devopsService.getJobXml(name);
//    }
//    
//    @Operation(summary = "修改指定作业")
//    @PutMapping("job/update/{name}")
//    public Restful<?> updJob(@PathVariable("name") String name, @RequestBody String xmlData) {
//    	return devopsService.updateJob(name, xmlData);
//    }
//    
//    @Operation(summary = "停止指定作业")
//    @PostMapping("job/stop/{name}/{number}")
//    public Restful<?> stopJob(@PathVariable("name") String name, @PathVariable("number") String number) {
//    	return devopsService.stopJob(name, number);
//    }
//    
//    @Operation(summary = "删除指定作业")
//    @DeleteMapping("job/del/{name}")
//    public Restful<?> delJob(@PathVariable("name") String name) {
//    	return devopsService.delJob(name);
//    }
//    
//    @Operation(summary = "获取作业队列")
//    @GetMapping("queue/find/{status}")
//    public Restful<?> findQueue(@PathVariable("status") String status) {
//    	return devopsService.findQueue(status);
//    }
//    
//    @Operation(summary = "取消排队队列")
//    @DeleteMapping("queue/cancel/{id}")
//    public Restful<?> cancelQueue(@PathVariable("id") String id) {
//    	return devopsService.cancelQueue(id);
//    }

}
