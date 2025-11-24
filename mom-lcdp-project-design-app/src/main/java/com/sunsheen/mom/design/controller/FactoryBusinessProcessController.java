package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.ProcessDiagramSavaDto;
import com.sunsheen.mom.design.service.FactoryBusinessProcessService;
import com.sunsheen.mom.design.pojo.entity.FactoryBusinessProcess;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "工厂业务流程图管理")
@RestController
@RequestMapping("/businessProcess")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class FactoryBusinessProcessController {
    @Resource
    FactoryBusinessProcessService factoryBusinessProcessService;

    @Operation(summary = "获取工厂业务流程图")
    @GetMapping("/process_diagram/{businessFlowId}")
    public Restful getFactoryBusinessProcessData(@PathVariable("businessFlowId")String businessFlowId) {
        return factoryBusinessProcessService.getFactoryBusinessProcessData(businessFlowId);
    }

    @Operation(summary = "保存工厂业务流程图")
    @PostMapping("/process_diagram/save")
    public Restful saveFactoryBusinessProcessData(@RequestBody ProcessDiagramSavaDto processDiagramSavaDto) {
        return factoryBusinessProcessService.save(processDiagramSavaDto);
    }

    @Operation(summary = "获取工厂数据流程图DFD0")
    @GetMapping("/data_flow_diagram/{businessFlowId}")
    public Restful getFactoryDataFlowProcessData(@PathVariable("businessFlowId")String businessFlowId) {
        return factoryBusinessProcessService.getFactoryBusinessDataFlowData(businessFlowId);
    }
}
