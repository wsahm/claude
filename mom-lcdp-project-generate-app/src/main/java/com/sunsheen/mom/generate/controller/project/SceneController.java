package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneDto;
import com.sunsheen.mom.generate.pojo.enums.log.FileTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.LogOperationEnums;
import com.sunsheen.mom.generate.service.SceneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "场景管理")
@RestController
@RequestMapping("scene")
@CheckHealth
public class SceneController {


    private final SceneService sceneService;

    public SceneController(SceneService sceneService) {
        this.sceneService = sceneService;
    }

    @Operation(summary = "获取工程下所有场景")
    @GetMapping("all")
    public Restful getAll(@RequestParam("projectName") String projectName) {
        return sceneService.getAll(projectName);
    }

    @Operation(summary = "获取场景内容")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneService.get(projectName, code);
    }

    @Log(type = FileTypeEnums.SCENE, operation = LogOperationEnums.ADD)
    @Operation(summary = "新建场景")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return sceneService.create(addDto);
    }
    
    @Log(type = FileTypeEnums.SCENE, operation = LogOperationEnums.UPDATE)
    @Operation(summary = "保存场景")
    @PostMapping("save")
    public Restful save(@RequestBody SceneDto sceneDto) {
        return sceneService.save(sceneDto);
    }

    @Log(type = FileTypeEnums.SCENE, operation = LogOperationEnums.DEL)
    @Operation(summary = "删除场景")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneService.delete(projectName, code);
    }

    @Log(type = FileTypeEnums.SCENE, operation = LogOperationEnums.RENAME)
    @Operation(summary = "场景重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody SceneDto sceneDto) {
        return sceneService.rename(sceneDto.getProjectName(), sceneDto.getCode(), sceneDto.getName());
    }
}
