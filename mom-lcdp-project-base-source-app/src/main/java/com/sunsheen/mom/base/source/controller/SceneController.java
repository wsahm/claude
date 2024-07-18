package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.base.source.service.SceneService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "资源管理")
@RestController
@RequestMapping("scene")
@RequiredArgsConstructor
public class SceneController {

    public final SceneService sceneService;

    @Operation(summary = "查询所有的场景")
    @GetMapping("find")
    private Restful findAll(ResourceLimitDto resourceLimitDto) {
        return sceneService.findAll(resourceLimitDto);
    }

}
