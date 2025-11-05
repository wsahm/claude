package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.dto.SystemUseCaseConfirmAddDto;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramCreateDto;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramSavaDto;
import com.sunsheen.mom.design.pojo.entity.SystemConfirmUseCaseEnterprise;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagramEnterprise;
import com.sunsheen.mom.design.service.UseCaseDiagramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用例图管理")
@RestController
@RequestMapping("/usecase-diagram")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class UseCaseDiagramController {
    @Resource
    UseCaseDiagramService useCaseDiagramService;

    @Operation(summary = "创建用例图")
    @PostMapping("/create")
    @Log(value = "创建用例图")
    public Restful addUseCaseDiagram(@RequestParam("sceneId") String sceneId,@RequestParam("name")String name){
        return useCaseDiagramService.addUseCaseDiagram(sceneId,name);
    }

    @Operation(summary = "重命名用例图")
    @PostMapping("/rename")
    @Log(value = "重命名用例图")
    public Restful renameUseCaseDiagram(@RequestParam("useCaseDiagramId") String useCaseDiagramId,@RequestParam("newName")String newName){
        return useCaseDiagramService.renameUseCaseDiagram(useCaseDiagramId,newName);
    }

    @Operation(summary = "生成用例图")
    @PostMapping("/generate")
    public Restful generateUseCaseDiagram(@RequestBody UseCaseDiagramCreateDto useCaseDiagramCreateDto){
        return useCaseDiagramService.generateCandidateSystemUseCase(useCaseDiagramCreateDto);
    }

    @Operation(summary = "获取用例图列表")
    @GetMapping("/list/{sceneId}")
    public Restful getList(@PathVariable("sceneId") String sceneId){
        return useCaseDiagramService.getList(sceneId);
    }

    @Operation(summary = "获取用例图")
    @GetMapping("/get/{useCaseDiagramId}")
    public Restful getContent(@PathVariable("useCaseDiagramId") String useCaseDiagramId){
        return useCaseDiagramService.getContent(useCaseDiagramId);
    }

    @Operation(summary = "保存用例图")
    @PostMapping("/save")
    @Log(value = "保存用例图")
    @NotFilterXss
    public Restful saveUseCaseDiagram(@RequestBody UseCaseDiagramSavaDto useCaseDiagramSavaDto){
        return useCaseDiagramService.saveUseCaseDiagram(useCaseDiagramSavaDto);
    }

    @Operation(summary = "获取业务用例信息")
    @GetMapping("/usecase/business/info/{id}")
    public Restful getBusinessUseCaseInfo(@PathVariable("id")String id){
        return useCaseDiagramService.getBusinessUseCaseInfo(id);
    }

    @Operation(summary = "获取系统用例信息")
    @GetMapping("/usecase/system/info/{systemUseCaseId}")
    public Restful getSystemUseCaseInfo(@PathVariable("systemUseCaseId") String systemUseCaseId){
        return useCaseDiagramService.getSystemUseCaseinfo(systemUseCaseId);
    }

    @Operation(summary = "保存确认系统用例")
    @PostMapping("/usecase/system/add")
    @Log(value = "保存确认系统用例")
    public Restful addSystemUseCaseConfirm(@RequestBody List<SystemUseCaseConfirmAddDto> systemUseCaseConfirm){
        return useCaseDiagramService.addSystemUseCaseConfirm(systemUseCaseConfirm);
    }

    @Operation(summary = "获取确认系统用例详情")
    @GetMapping("/usecase/system/detail/{itemId}")
    public Restful getSystemUseCaseConfirm(@PathVariable("itemId") String itemId){
        return useCaseDiagramService.getSystemUseCaseConfirm(itemId);
    }

    @Operation(summary = "删除用例图")
    @DeleteMapping("/delete/{useCaseDiagramId}")
    @Log(value = "删除用例图")
    public Restful deleteUseCaseDiagram(@PathVariable("useCaseDiagramId")String useCaseDiagramId){
        return useCaseDiagramService.deleteUseCaseDiagram(useCaseDiagramId);
    }

    @Operation(summary = "企业运营管控-获取用例图")
    @GetMapping("/enterprise/generate/{operationControlViewId}")
    public Restful generateUseCaseDiagramEnterprise(@PathVariable("operationControlViewId") String operationControlViewId){
        return useCaseDiagramService.getUseCaseDiagramEnterprise(operationControlViewId);
    }

    @Operation(summary = "企业运营管控-保存用例图")
    @PostMapping("/enterprise/save")
    @Log(value = "保存用例图")
    @NotFilterXss
    public Restful saveUseCaseDiagramEnterprise(@RequestBody UseCaseDiagramEnterprise useCaseDiagramEnterprise){
        return useCaseDiagramService.saveUseCaseDiagramEnterprise(useCaseDiagramEnterprise);
    }

    @Operation(summary = "企业运营管控-获取业务用例信息")
    @GetMapping("/enterprise/business/{itemId}")
    public Restful getBusinessUseCaseEnterpriseInfo(@PathVariable("itemId") String itemId){
        return useCaseDiagramService.getBusinessUseCaseEnterpriseInfo(itemId);
    }

    @Operation(summary = "企业运营管控-获取确认系统用例信息")
    @GetMapping("/enterprise/systemusecase-confirm/{itemId}")
    public Restful getSystemUseCaseConfirmEnterpriseInfo(@PathVariable("itemId") String itemId){
        return useCaseDiagramService.getSystemUseCaseConfirmEnterpriseInfo(itemId);
    }

    @Operation(summary = "企业运营管控-保存确认系统用例")
    @PostMapping("/enterprise/systemusecase-confirm/add")
    @Log(value = "保存确认系统用例")
    public Restful addSystemUseCaseConfirmEnterprise(@RequestBody List<SystemConfirmUseCaseEnterprise> systemUseCaseConfirm){
        return useCaseDiagramService.addSystemUseCaseConfirmEnterprise(systemUseCaseConfirm);
    }

}
