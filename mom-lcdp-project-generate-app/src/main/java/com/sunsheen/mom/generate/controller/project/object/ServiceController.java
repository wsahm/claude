package com.sunsheen.mom.generate.controller.project.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceSaveDto;
import com.sunsheen.mom.generate.service.ServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "内部接口")
@RestController
@RequestMapping("object/in-service")
public class ServiceController {

    private final ServiceService serviceService;

    public ServiceController(ServiceService objectService) {
        this.serviceService = objectService;
    }

    @Operation(summary = "获取所有内部接口")
    @GetMapping("all")
    public Restful getAll(@RequestParam String projectName, @RequestParam String sceneId) {
        return serviceService.getAll(projectName, sceneId);
    }

    @Operation(summary = "创建内部接口")
    @PostMapping("create")
    public Restful create(@RequestBody ServiceSaveDto serviceSaveDto) {
        return serviceService.create(serviceSaveDto);
    }

    @Operation(summary = "修改内部接口")
    @PutMapping("update")
    public Restful update(@RequestBody ServiceSaveDto serviceSaveDto) {
        return serviceService.update(serviceSaveDto);
    }

    @Operation(summary = "根据工程名字,查询das注册中心的接口")
    @GetMapping("das-service")
    public Restful getDasService(@RequestParam String projectName) {
        return serviceService.getDasService(projectName);
    }
}
