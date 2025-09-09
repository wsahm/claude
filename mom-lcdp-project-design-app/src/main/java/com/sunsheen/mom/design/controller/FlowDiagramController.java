package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.SystemUseCaseConfirmAddDto;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramCreateDto;
import com.sunsheen.mom.design.service.FlowDiagramService;
import com.sunsheen.mom.design.service.UseCaseDiagramService;
import com.sunsheen.mom.design.util.DrawioParser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public Restful getGeneralFlowDiagram(@PathVariable("sceneId")String sceneId){
        return flowDiagramService.getGeneralFlowDiagram(sceneId);
    }

}
