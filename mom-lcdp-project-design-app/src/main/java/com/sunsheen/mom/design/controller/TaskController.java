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
        ResponseEntity<Restful<TaskDetailDto>> taskDetail = momrcApi.getTaskDetail(taskId);
        return Restful.builder().data(taskDetail.getBody().getData()).build();
    }

    @Operation(summary = "拉取文件并解析")
    @GetMapping(value = "/parse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Log
    public SseEmitter parse(@Log(param = "taskId") @RequestParam("taskId") String taskId, @RequestParam("projectId") String projectId) {
        return taskService.pullAndParse(taskId,projectId);
    }

}