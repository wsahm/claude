package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;

import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.DataFlowDiagramSaveDto;
import com.sunsheen.mom.design.service.DataFlowDiagramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据流图管理")
@RestController
@RequestMapping("/data-flow")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class DataFlowDiagramController {
    @Resource
    DataFlowDiagramService dataFlowDiagramService;
    @GetMapping("/get/{sceneId}")
    @Operation(summary = "获取DFD图")
    public Restful getDataFlowDiagram(@PathVariable("sceneId")String sceneId){
        return dataFlowDiagramService.getDataFlowDiagram(sceneId);
    }

    @GetMapping("/reset/{sceneId}")
    @Operation(summary = "重置DFD1图")
    @Log(value = "重置DFD1图")
    public Restful resetDataFlowDiagram(@PathVariable("sceneId")String sceneId){
        return dataFlowDiagramService.reset(sceneId);
    }

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "保存DFD图")
    @Log(value = "保存DFD图")
    @NotFilterXss
    public Restful saveDataFlowDiagram(@RequestBody DataFlowDiagramSaveDto dataFlowDiagramSaveDto){
        return dataFlowDiagramService.save(dataFlowDiagramSaveDto);
    }

    @GetMapping("/objects/get/{sceneId}")
    @Operation(summary = "获取对象库")
    public Restful getObjects(@PathVariable("sceneId")String sceneId){
        return  dataFlowDiagramService.getObjects(sceneId);
    }

    @GetMapping("/process/library/get/{sceneId}")
    @Operation(summary = "获取进程库")
    public Restful getProcessLibrary(@PathVariable("sceneId")String sceneId){
        return  dataFlowDiagramService.getProcessLibrary(sceneId);
    }

    @GetMapping("/actors/get/{sceneId}")
    @Operation(summary = "获取角色库")
    public Restful getActors(@PathVariable("sceneId")String sceneId){
        return  dataFlowDiagramService.getActors(sceneId);
    }


}
