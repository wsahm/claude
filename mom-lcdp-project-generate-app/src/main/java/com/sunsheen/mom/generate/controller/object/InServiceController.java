package com.sunsheen.mom.generate.controller.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceCreateDto;
import com.sunsheen.mom.generate.service.object.InServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "内部接口")
@RestController
@RequestMapping("object/in-service")
public class InServiceController {

    private final InServiceService inServiceService;

    public InServiceController(InServiceService objectService) {
        this.inServiceService = objectService;
    }

    @Operation(summary = "获取所有内部接口")
    @GetMapping("all")
    public Restful getInService(@RequestParam String projectName, @RequestParam String parentId) {
        return inServiceService.getAll(projectName, parentId);
    }

    @Operation(summary = "创建内部接口")
    @PostMapping("create")
    public Restful createInService(@RequestBody InServiceCreateDto inServiceCreateDto) {
        return inServiceService.create(inServiceCreateDto);
    }

    @Operation(summary = "修改内部接口")
    @PutMapping("update")
    public Restful updateInService(@RequestBody InServiceCreateDto inServiceCreateDto) {
        return inServiceService.update(inServiceCreateDto);
    }

    @Operation(summary = "根据工程名字,查询das注册中心的接口")
    @GetMapping("das-service")
    public Restful getDasService(@RequestParam String projectName) {
        return inServiceService.getDasService(projectName);
    }
}
