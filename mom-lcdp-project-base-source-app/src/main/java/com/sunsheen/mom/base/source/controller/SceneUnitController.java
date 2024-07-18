package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.service.SceneUnitService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "资源管理")
@RestController
@RequestMapping("scene-unit")
@RequiredArgsConstructor
public class SceneUnitController {

    public final SceneUnitService sceneUnitService;

    @Operation(summary = "查询所有的场景单元")
    @GetMapping("find")
    private Restful findAll(ResourceLimitDto resourceLimitDto) {
        return sceneUnitService.findAll(resourceLimitDto);
    }

}
