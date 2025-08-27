package com.sunsheen.mom.generate.controller.project.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.project.object.ServiceDto;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import com.sunsheen.mom.generate.service.ServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "接口服务")
@RestController
@RequestMapping("object/service")
@CheckHealth
public class ServiceController {

    private final ServiceService serviceService;

    public ServiceController(ServiceService objectService) {
        this.serviceService = objectService;
    }

    @Operation(summary = "获取所有服务")
    @GetMapping("all")
    public Restful getAll(@RequestParam("projectName") String projectName, @RequestParam("parentCode") String parentCode) {
        return serviceService.getAll(projectName, parentCode);
    }

    @ValidatorLock
    @Operation(summary = "创建服务")
    @PostMapping("create")
    public Restful create(@RequestBody ServiceDto serviceSaveDto) {
        return serviceService.create(serviceSaveDto);
    }

    @ValidatorLock
    @Operation(summary = "修改服务")
    @PutMapping("update")
    public Restful update(@RequestBody ServiceDto serviceSaveDto) {
        return serviceService.update(serviceSaveDto);
    }
    
    @Operation(summary = "根据工程名字,查询注册中心中构建接口")
    @GetMapping("das-service")
    public Restful getDasService(@RequestParam(value = "projectName", required = false) String projectName) {
        return serviceService.getDasService(projectName);
    }

    @Operation(summary = "查询此接口所有的关联关系")
    @GetMapping("reference")
    public Restful findReference(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return serviceService.findReference(projectName, code);
    }

    @ValidatorLock
    @Operation(summary = "删除服务")
    @DeleteMapping("delete")
    public Restful delete(@RequestBody ServiceDto serviceDto) {
        return serviceService.delete(serviceDto.getProjectName(), serviceDto.getCode(), serviceDto.getReference());
    }
}
