package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.service.FactoryBusinessProcessService;
import com.sunsheen.mom.design.pojo.entity.FactoryBusinessProcess;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "工厂业务流程图管理")
@RestController
@RequestMapping("/businessProcess")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class FactoryBusinessProcessController {
    @Resource
    FactoryBusinessProcessService factoryBusinessProcessService;

    @Operation(summary = "获取工厂业务流程图")
    @GetMapping("/process_diagram/{factoryId}")
    public Restful getFactoryBusinessProcessData(@PathVariable("factoryId")String factoryId) {
        return factoryBusinessProcessService.getFactoryBusinessProcessData(factoryId);
    }
}
