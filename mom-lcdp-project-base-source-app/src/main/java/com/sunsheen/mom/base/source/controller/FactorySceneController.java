package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.service.FactoryRegionService;
import com.sunsheen.mom.base.source.service.FactorySceneService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName: FactorySceneController
 * Package: com.sunsheen.mom.base.source.controller
 * Description:
 *
 * @Author 杨晗宇
 * @Create 2025/7/16 17:28
 * @Version 1.0
 */
@Tag(name = "资源管理")
@RestController
@RequestMapping("factory_scene")
@RequiredArgsConstructor
public class FactorySceneController {

    public final FactorySceneService factorySceneService;

    @Operation(summary = "查询所有的业务场景")
    @GetMapping("find")
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        return factorySceneService.findAll(resourceLimitDto);
    }
}
