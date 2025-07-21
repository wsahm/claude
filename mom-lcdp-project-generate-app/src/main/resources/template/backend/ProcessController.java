package com.sunsheen.mom.${package-name}.controller;

import com.sunsheen.mom.${package-name}.pojo.dto.LaunchProcessDto;
import com.sunsheen.mom.${package-name}.service.ProcessService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/process")
public class ProcessController {

    @Resource
    private ProcessService processService;

    @Operation(description = "启动流程")
    @PostMapping("/launch-process")
    public Restful<?> launchProcess(@RequestBody LaunchProcessDto dto) {
        try {
            String id = processService.launchProcess(dto);
            return Restful.success(id);
        }catch (Exception e) {
            e.printStackTrace();
            return Restful.error(e.getMessage());
        }
    }

    @Operation(description = "获取流程下全部的实例")
    @GetMapping("/get-task-by-process-id")
    public Restful<?> getTaskByProcessId(@RequestParam("processId") String processId) {
        try {
            Object data = processService.getTaskByProcessId(processId);
            return Restful.success("", data);
        }catch (Exception e) {
            return Restful.error(e.getMessage());
        }
    }

    @Operation(summary = "通过流程实例id获取实例中的变量")
    @GetMapping("/get-task-variable-by-task-id")
    public Restful<?> getTaskVariableByTaskId(@RequestParam("taskId") String taskId) {
        try {
            Object data = processService.getTaskVariableByTaskId(taskId);
            return Restful.success("", data);
        }catch (Exception e) {
            e.printStackTrace();
            return Restful.error(e.getMessage());
        }
    }
}
