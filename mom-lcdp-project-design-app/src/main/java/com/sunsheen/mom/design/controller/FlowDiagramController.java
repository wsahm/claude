package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramTotalSaveDto;
import com.sunsheen.mom.design.service.FlowDiagramService;
import com.sunsheen.mom.design.annotation.Log;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "流程图管理")
@RestController
@RequestMapping("/flow-diagram")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class FlowDiagramController {
    @Resource
    FlowDiagramService flowDiagramService;

    @Operation(summary = "获取流程总图")
    @GetMapping("/general/{sceneId}")
    public Restful getGeneralFlowDiagramTotl(@PathVariable("sceneId")String sceneId){
        return flowDiagramService.getGeneralFlowTotalDiagram(sceneId);
    }

    @Operation(summary = "保存流程总图")
    @PostMapping("/total/save")
    @Log(value = "保存流程总图")
    @NotFilterXss
    public Restful saveFlowDiagramTotal(@RequestBody FlowDiagramTotalSaveDto flowDiagramTotalSaveDto){
        return flowDiagramService.saveFlowDiagramTotal(flowDiagramTotalSaveDto);
    }

    @Operation(summary = "重置流程总图")
    @GetMapping("/reset/{sceneId}")
    public Restful resetGeneralFlowDiagramTotl(@PathVariable("sceneId")String sceneId){
        return flowDiagramService.resetFlowTotalDiagram(sceneId);
    }

    @Operation(summary = "获取流程图")
    @GetMapping("/get/{useCaseDiagramId}")
    public Restful getGeneralFlowDiagram(@PathVariable("useCaseDiagramId")String useCaseDiagramId){
        return flowDiagramService.getFlowDiagram(useCaseDiagramId);
    }

    @Operation(summary = "保存流程图")
    @PostMapping("/save")
    @Log(value = "保存流程图")
    @NotFilterXss
    public Restful saveFlowDiagram(@RequestBody FlowDiagramSaveDto flowDiagramSaveDto){
        return flowDiagramService.saveFlowDiagram(flowDiagramSaveDto);
    }

    @Operation(summary = "获取系统用例信息")
    @GetMapping("system-usecase/get/{itemId}")
    public Restful getSystemUseCase(@PathVariable("itemId")String itemId){
        return flowDiagramService.getSystemUseCase(itemId);
    }
}
