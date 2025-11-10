package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.entity.OperationControlIndicator;
import com.sunsheen.mom.design.service.OperationControlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "企业运营管控管理")
@RestController
@RequestMapping("/operation-control")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class OperationControlController {
    private final OperationControlService operationControlService;

    public OperationControlController(OperationControlService operationControlService) {
        this.operationControlService = operationControlService;
    }

    @Operation(summary = "获取工程指标信息")
    @GetMapping("/indicators/get/{projectId}")
    public Restful getIndicatorsInfo(@PathVariable("projectId") String projectId){
        List<OperationControlIndicator> indicatorsInfo = operationControlService.getIndicatorsInfo(projectId);
        return Restful.builder().data(indicatorsInfo).build();
    }

    @Operation(summary = "获取视图界面功能列表")
    @GetMapping("/view/features/get/{operationControlViewId}")
    public Restful getViewInterfaceFeatureList(@PathVariable("operationControlViewId") String operationControlViewId){
        return  operationControlService.getViewInterfaceFeatureList(operationControlViewId);
    }

}
