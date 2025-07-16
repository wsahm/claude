package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.FactoryRegionService;
import com.sunsheen.mom.base.source.service.FactoryService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: FactoryRegionController
 * Package: com.sunsheen.mom.base.source.controller
 * Description:
 *
 */
@Tag(name = "资源管理")
@RestController
@RequestMapping("factory_region")
@RequiredArgsConstructor
public class FactoryRegionController {

    public final FactoryRegionService factoryRegionService;

    @Operation(summary = "查询所有的业务域")
    @GetMapping("find")
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        return factoryRegionService.findAll(resourceLimitDto);
    }
}
