package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitDto;
import com.sunsheen.mom.generate.pojo.enums.log.FileTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.LogOperationEnums;
import com.sunsheen.mom.generate.service.SceneUnitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "场景单元管理")
@RestController
@RequestMapping("scene-unit")
@CheckHealth
public class SceneUnitController {

    private final SceneUnitService sceneUnitService;

    public SceneUnitController(SceneUnitService sceneUnitService) {
        this.sceneUnitService = sceneUnitService;
    }

    @Operation(summary = "获取场景单元内容")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneUnitService.get(projectName, code);
    }

    @Operation(summary = "获取场景单元下的页面,页面逻辑流,服务等关系")
    @GetMapping("ref")
    public Restful getAllPageAndRef(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneUnitService.getRef(projectName, code);
    }

    @Log(type = FileTypeEnums.SCENEUNIT, operation = LogOperationEnums.ADD)
    @Operation(summary = "新建场景单元")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return sceneUnitService.create(addDto);
    }

    @Log(type = FileTypeEnums.SCENEUNIT, operation = LogOperationEnums.UPDATE)
    @Operation(summary = "保存场景单元")
    @PostMapping("save")
    public Restful save(@RequestBody SceneUnitDto sceneUnitDto) {
        return sceneUnitService.save(sceneUnitDto);
    }

    @Log(type = FileTypeEnums.SCENEUNIT, operation = LogOperationEnums.DEL)
    @Operation(summary = "删除场景单元")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return sceneUnitService.delete(projectName, code);
    }

    @Log(type = FileTypeEnums.SCENEUNIT, operation = LogOperationEnums.RENAME, msg = "{account}重命名了{projectName}的场景单元{code}")
    @Operation(summary = "场景单元重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody SceneUnitDto sceneUnitDto) {
        return sceneUnitService.rename(sceneUnitDto.getProjectName(), sceneUnitDto.getCode(), sceneUnitDto.getName());
    }
}
