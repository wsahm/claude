package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "日志管理")
@RestController
@RequestMapping("/log")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class LogController {
    @Autowired
    LogService logService;

    @Operation(summary = "获取系统操作日志记录")
    @GetMapping("/get")
    @ResponseBody
    public Restful getSystemOperationLog(@RequestParam("taskId")String taskId, @RequestParam("userId")String userId){
        return logService.getSystemOperationLog(taskId, userId);
    }
}
