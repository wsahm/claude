package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.service.FlowDiagramService;
import com.sunsheen.mom.design.util.DrawioParser;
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
    @Resource
    DrawioParser drawioParser;

    @Operation(summary = "获取流程总图")
    @GetMapping("/general/{sceneId}")
    public Restful getGeneralFlowDiagramTotl(@PathVariable("sceneId")String sceneId){
        return flowDiagramService.getGeneralFlowTotalDiagram(sceneId);
    }

    @Operation(summary = "获取流程图")
    @GetMapping("/get/{useCaseDiagramId}")
    public Restful getGeneralFlowDiagram(@PathVariable("useCaseDiagramId")String useCaseDiagramId){
        return flowDiagramService.getFlowDiagram(useCaseDiagramId);
    }

}
