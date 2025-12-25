package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.api.MomrcApi;
import com.sunsheen.mom.design.pojo.dto.TaskDetailDto;
import com.sunsheen.mom.design.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "任务信息管理")
@RestController
@RequestMapping("/task")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class TaskController {
    @Resource
    MomrcApi momrcApi;
    @Resource
    private TaskService taskService;

    @Operation(summary = "获取任务信息")
    @GetMapping("/get/{taskId}")
    public Restful getInfo(@PathVariable("taskId") String taskId){
        return taskService.getTaskInfo(taskId);
    }

    @Operation(summary = "拉取文件并解析")
    @GetMapping(value = "/parse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Log(value = "拉取需求成果物文件并解析")
    public SseEmitter parse(@RequestParam("taskId") String taskId, @RequestParam("projectId") String projectId) {
        return taskService.pullAndParse(taskId, projectId, true,true);
    }

    @Operation(summary = "检查前置成果物是否变化")
    @GetMapping("/check")
    public Restful getInfo(@RequestParam("taskId") String taskId, @RequestParam("projectId") String projectId){
        return taskService.checkPre(taskId, projectId);
    }


}