package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.AnalysisDesignPictureDto;
import com.sunsheen.mom.design.service.AnalysisDesignPictureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "分析设计结果图片")
@RestController
@RequestMapping("/analysisDesignPicture")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class AnalysisDesignPictureController {
    @Resource
    AnalysisDesignPictureService analysisDesignPictureService;
    @Operation(summary = "存储用例分析结果图片")
    @PostMapping("/saveUseCaseDiagram")
    @Log(value = "存储用例分析结果图片")
    public Restful saveUseCaseDiagram(@RequestBody AnalysisDesignPictureDto analysisDesignPictureDto){
        String type = "usecase";
        return analysisDesignPictureService.saveOrUpdateByItermId(analysisDesignPictureDto.getItermId(), type, analysisDesignPictureDto.getData());
    }
    @Operation(summary = "存储流程分析结果图片")
    @PostMapping("/saveFlowDiagram")
    @Log(value = "存储流程分析结果图片")
    public Restful saveFlowDiagram(@RequestBody AnalysisDesignPictureDto analysisDesignPictureDto){
        String type = "flow";
        return analysisDesignPictureService.saveOrUpdateByItermId(analysisDesignPictureDto.getItermId(), type, analysisDesignPictureDto.getData());
    }
    @Operation(summary = "存储功能分析结果图片")
    @PostMapping("/saveFunctionDiagram")
    @Log(value = "存储功能分析结果图片")
    public Restful saveFunctionDiagram(@RequestBody AnalysisDesignPictureDto analysisDesignPictureDto){
        String type = "function";
        return analysisDesignPictureService.saveOrUpdateByItermId(analysisDesignPictureDto.getItermId(), type, analysisDesignPictureDto.getData());
    }
    @Operation(summary = "存储数据流分析结果图片")
    @PostMapping("/saveDataFlowDiagram")
    @Log(value = "存储数据流分析结果图片")
    public Restful saveDataFlowDiagram(@RequestBody AnalysisDesignPictureDto analysisDesignPictureDto){
        String type = "dataFlow";
        return analysisDesignPictureService.saveOrUpdateByItermId(analysisDesignPictureDto.getItermId(), type, analysisDesignPictureDto.getData());
    }
    @Operation(summary = "存储时序交互分析结果图片")
    @PostMapping("/saveTimeInteractiveDiagram")
    @Log(value = "存储时序交互分析结果图片")
    public Restful saveTimeInteractiveDiagram(@RequestBody AnalysisDesignPictureDto analysisDesignPictureDto){
        String type = "timeInteractive";
        return analysisDesignPictureService.saveOrUpdateByItermId(analysisDesignPictureDto.getItermId(), type, analysisDesignPictureDto.getData());
    }

    @Operation(summary = "获取用例分析结果图片")
    @GetMapping("/getUseCaseDiagram/{itermId}")
    public Restful getUseCaseDiagram(@PathVariable("itemId")String itemId){
        String type = "usecase";
        return analysisDesignPictureService.queryByItermId(itemId, type);
    }
    @Operation(summary = "获取流程分析结果图片")
    @GetMapping("/getFlowDiagram/{itermId}")
    public Restful getFlowDiagram(@PathVariable("itemId")String itemId){
        String type = "flow";
        return analysisDesignPictureService.queryByItermId(itemId, type);
    }
    @Operation(summary = "获取功能分析结果图片")
    @GetMapping("/getFunctionDiagram/{itermId}")
    public Restful getFunctionDiagram(@PathVariable("itemId")String itemId){
        String type = "function";
        return analysisDesignPictureService.queryByItermId(itemId, type);
    }
    @Operation(summary = "获取数据流分析结果图片")
    @GetMapping("/getDataFlowDiagram/{itermId}")
    public Restful getDataFlowDiagram(@PathVariable("itemId")String itemId){
        String type = "dataFlow";
        return analysisDesignPictureService.queryByItermId(itemId, type);
    }
    @Operation(summary = "获取时序交互分析结果图片")
    @GetMapping("/getTimeInteractiveDiagram/{itermId}")
    public Restful getTimeInteractiveDiagram(@PathVariable("itemId")String itemId){
        String type = "timeInteractive";
        return analysisDesignPictureService.queryByItermId(itemId, type);
    }
}
