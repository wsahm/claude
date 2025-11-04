package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.DataFlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.entity.DataFlowDiagramFactory;
import com.sunsheen.mom.design.service.DataFlowDiagramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "工厂业务流程数据流图管理")
@RestController
@RequestMapping("/data-flow-factory")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class DataFlowDiagramFactoryController {
    @Resource
    DataFlowDiagramService dataFlowDiagramService;
    @GetMapping("/get/{bpdId}")
    @Operation(summary = "获取工厂数据流图")
    public Restful getDataFlowDiagram(@PathVariable("bpdId")String bpdId){
        return dataFlowDiagramService.getDataFlowDiagramFactory(bpdId);
    }

    @PostMapping("/save")
    @Operation(summary = "保存工厂数据流图")
    @Log(value = "保存数据流图")
    @NotFilterXss
    public Restful saveDataFlowDiagramFactory(@RequestBody DataFlowDiagramFactory dataFlowDiagramFactory){
        return dataFlowDiagramService.saveDataFlowDiagramFactory(dataFlowDiagramFactory);
    }

}
