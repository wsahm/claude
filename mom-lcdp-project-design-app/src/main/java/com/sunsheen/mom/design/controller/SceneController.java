package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.service.SceneService;
import com.sunsheen.mom.design.util.SceneDataParser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "场景管理")
@RestController
@RequestMapping("/scene")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class SceneController {
    @Resource
    SceneService sceneService;
    @Autowired
    private SceneDataParser sceneDataParser;

    @Operation(summary = "获取场景描述")
    @GetMapping("/description/{id}")
    public Restful getSceneDescription(@PathVariable("id") String id){
        return sceneService.getscennDescription(id);
    }

    @Operation(summary = "获取场景单元列表")
    @GetMapping("/unit/list/{sceneId}")
    public Restful getSceneUnitList(@PathVariable("sceneId") String sceneId){
        return sceneService.getSceneUnitList(sceneId);
    }

    @Operation(summary = "获取场景单元详情")
    @GetMapping("/unit/detail/{sceneUnitId}")
    public Restful getSceneUnitDetail(@PathVariable("sceneUnitId") String sceneUnitId){
        return sceneService.getSceneUnitDetail(sceneUnitId);
    }
}
