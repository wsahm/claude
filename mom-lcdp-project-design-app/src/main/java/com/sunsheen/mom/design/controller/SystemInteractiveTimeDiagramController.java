package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.dto.SystemInteractiveTimeDiagramSaveDto;
import com.sunsheen.mom.design.service.SystemInteractiveTimeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统交互时序图管理")
@RestController
@RequestMapping("/system-interface-time-diagram")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class SystemInteractiveTimeDiagramController {
    @Resource
    SystemInteractiveTimeService SITDiagramService;

    @Operation(summary = "获取指定用例模块设计的相关实体")
    @GetMapping("/getRelateOs/")
    @ResponseBody
    public Restful getModuleRelateObjects(@RequestParam("sceneId")String sceneId, @RequestParam("usecaseModuleName")String usecaseModuleName){
        return SITDiagramService.getModuleRelateObjects(sceneId, usecaseModuleName);
    }

    @Operation(summary = "获取系统交互时序图")
    @GetMapping("/get/{systemUseCaseId}")
    public Restful getSitDiagram(@RequestParam("systemUseCaseId")String useCaseDiagramId){
        return SITDiagramService.getSITDiagram(useCaseDiagramId, null);
    }

    @Operation(summary = "选取多个实体对象，并获取系统交互时序图")
    @GetMapping("/get/")
    @ResponseBody
    public Restful getSitDiagram(@RequestParam("systemUseCaseId")String useCaseDiagramId, @RequestParam("objects")List<String> objects){
        return SITDiagramService.getSITDiagram(useCaseDiagramId, objects);
    }

    @Operation(summary = "获取指定系统交互时序图选定的实体")
    @GetMapping("/getObjectsOfSitDiagram/{systemUseCaseId}")
    public Restful getObjectsOfSitDiagram(@PathVariable("systemUseCaseId")String useCaseDiagramId){
        return SITDiagramService.getObjectsOfSitd(useCaseDiagramId);
    }

    @Operation(summary = "获取确认的系统用例信息")
    @GetMapping("/getSysUseCase/{systemUseCaseId}")
    public Restful getConfirmSystemUseCaseData(@PathVariable("systemUseCaseId")String useCaseDiagramId){
        return SITDiagramService.getConfirmSystemUseCaseData(useCaseDiagramId);
    }

    @Operation(summary = "保存系统时序交互图")
    @PostMapping("/save")
    @Log(value = "保存系统时序交互图")
    @NotFilterXss
    public Restful saveSitDiagram(@RequestBody SystemInteractiveTimeDiagramSaveDto sitDiagramSaveDto){
        return SITDiagramService.saveSITDiagram(sitDiagramSaveDto);
    }

    @Operation(summary = "删除系统时序交互图")
    @PostMapping("/delete")
    @Log(value = "删除系统交互时序图")
    public Restful deleteSitDiagram(@RequestBody SystemInteractiveTimeDiagramSaveDto sitDiagramSaveDto){
        return SITDiagramService.saveSITDiagram(sitDiagramSaveDto);
    }

    @Operation(summary = "获取时序交互信息")
    @GetMapping("/getSysInterInfo/{itemId}")
    public Restful getFunctionInteractiveInfo(@PathVariable("itemId")String itemId){
        return SITDiagramService.getSystemInteractiveInfomation(itemId);
    }

    @Operation(summary = "企业运营管控-获取用例信息")
    @GetMapping("/EnterpriseUseCaseInfo/{itemId}")
    public Restful getEntUseCaseInfo(@PathVariable("itemId")String itemId){
        return SITDiagramService.getEnterpriseUseCaseInfo(itemId);
    }
    @Operation(summary = "企业运营管控-获取用例涉及实体")
    @GetMapping("/EnterpriseRelateObjects/{itemId}")
    public Restful getEntRelateObjects(@PathVariable("itemId")String itemId){
        return SITDiagramService.getEnterpriseRelateObjects(itemId);
    }
    @Operation(summary = "企业运营管控-获取交互时序分析图")
    @GetMapping("/EnterpriseInteractiveTimeDiagram/")
    @ResponseBody
    public Restful getEntSitDiagram(@RequestParam("systemUseCaseId")String useCaseDiagramId, @RequestParam("objects")List<String> objects){
        return SITDiagramService.getEnterpriseInteractiveTimeDiagram(useCaseDiagramId, objects);
    }
}
