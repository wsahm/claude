package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramTotalSaveDto;
import com.sunsheen.mom.design.service.FunctionalModuleService;
import com.sunsheen.mom.design.util.DrawioParser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "功能模块图管理")
@RestController
@RequestMapping("/functional-module-diagram")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class FunctionalModuleController {
    @Resource
    FunctionalModuleService functionalModuleService;

    @Operation(summary = "获取功能模块图")
    @GetMapping("/get/{sceneId}")
    public Restful getFunctionalModuleDiagram(@PathVariable("sceneId")String sceneId){
        return functionalModuleService.getFunctionalModuleDiagram(sceneId);
    }

    @Operation(summary = "保存功能模块图")
    @PostMapping("/save")
    @Log(value = "保存功能模块图")
    @NotFilterXss
    public Restful saveFunctionalModuleDiagram(){
        return functionalModuleService.saveFunctionalModuleDiagram();
    }
}
