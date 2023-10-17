package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitCreateDto;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitSaveDto;
import com.sunsheen.mom.generate.service.SceneUnitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "场景单元管理")
@RestController
@RequestMapping("scene-unit")
public class SceneUnitController {

    private final SceneUnitService sceneUnitService;

    public SceneUnitController(SceneUnitService sceneUnitService) {
        this.sceneUnitService = sceneUnitService;
    }

    @Operation(summary = "获取场景单元内容")
    @GetMapping("get")
    public Restful get(@RequestParam String projectName, @RequestParam String fullPath) {
        return sceneUnitService.get(projectName, fullPath);
    }

    @Operation(summary = "新建场景单元")
    @PostMapping("create")
    public Restful create(@RequestBody SceneUnitCreateDto sceneUnitCreateDto) {
        return sceneUnitService.create(sceneUnitCreateDto);
    }

    @Operation(summary = "保存场景单元")
    @PostMapping("save")
    public Restful save(@RequestBody SceneUnitSaveDto sceneUnitSaveDto) {
        return sceneUnitService.save(sceneUnitSaveDto);
    }

    @Operation(summary = "删除场景单元")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam String projectName, @RequestParam String fullPath) {
        return sceneUnitService.delete(projectName, fullPath);
    }
}
