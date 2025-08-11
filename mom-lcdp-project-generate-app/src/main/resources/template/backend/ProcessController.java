package com.sunsheen.mom.${package-name}.controller;

import com.sunsheen.mom.${package-name}.pojo.dto.LaunchProcessDto;
import com.sunsheen.mom.${package-name}.pojo.query.QueryTableData;
import com.sunsheen.mom.${package-name}.pojo.vo.TableDataVo;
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

    @Operation(summary = "更新主表数据并发起流程")
    @PostMapping("/update-master-data-and-launch-process")
    public Restful<?> updateMasterDataAndLaunchProcess(@RequestBody LaunchProcessDto dto) {
        try {
            processService.updateMasterDataAndLaunchProcess(dto);
            return Restful.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Restful.error(e.getMessage());
        }
    }

    @Operation(summary = "更新数据")
    @PostMapping("/update-data")
    public Restful<?> updateData(@RequestBody LaunchProcessDto.TableData dto) {
        try {
            processService.updateData(dto);
            return Restful.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Restful.error(e.getMessage());
        }
    }

    @Operation(summary = "保存数据")
    @PostMapping("/save-data")
    public Restful<?> saveData(@RequestBody LaunchProcessDto dto) {
        try {
            processService.saveData(dto);
            return Restful.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Restful.error(e.getMessage());
        }
    }

    @Operation(summary = "保存数据并启动流程")
    @PostMapping("/launch-process")
    public Restful<?> launchProcess(@RequestBody LaunchProcessDto dto) {
        try {
            processService.launchProcess(dto);
            return Restful.success();
        }catch (Exception e) {
            e.printStackTrace();
            return Restful.error(e.getMessage());
        }
    }

    @Operation(summary = "查询主表中的数据树")
    @GetMapping("/get-tree-data")
    public Restful<?> getTreeData(@RequestParam("dataId") String dataId) {
        try {
            TableDataVo data = processService.getTreeData(dataId);
            return Restful.success("", data);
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

    @Operation(summary = "通过主表id获取主从表的全部数据")
    @PostMapping("/get-all-data-by-data-id")
    public Restful<?> getAllDataByDataId(@RequestBody QueryTableData params) {
        try {
            Object data = processService.getAllDataByDataId(params);
            return Restful.success("", data);
        }catch (Exception e) {
            e.printStackTrace();
            return Restful.error(e.getMessage());
        }
    }
}
