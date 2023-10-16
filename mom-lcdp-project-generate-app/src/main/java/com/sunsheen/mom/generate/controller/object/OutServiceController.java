package com.sunsheen.mom.generate.controller.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceCreateDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceCreateDto;
import com.sunsheen.mom.generate.service.object.InServiceService;
import com.sunsheen.mom.generate.service.object.OutServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "外部接口")
@RestController
@RequestMapping("object/out-service")
public class OutServiceController {

    private final OutServiceService outServiceService;

    public OutServiceController(OutServiceService outServiceService) {
        this.outServiceService = outServiceService;
    }

    @Operation(summary = "获取所有外部接口")
    @GetMapping("all")
    public Restful getInService(@RequestParam String projectName, @RequestParam String fullPath) {
        return outServiceService.getAll(projectName, fullPath);
    }

    @Operation(summary = "创建外部接口")
    @PostMapping("create")
    public Restful createInService(@RequestBody OutServiceCreateDto outServiceCreateDto) {
        return outServiceService.create(outServiceCreateDto);
    }

    @Operation(summary = "修改外部接口")
    @PutMapping("update")
    public Restful updateInService(@RequestBody OutServiceCreateDto outServiceCreateDto) {
        return outServiceService.update(outServiceCreateDto);
    }
}
