package com.sunsheen.mom.generate.controller.project.factory;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.RenameDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryModelDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryProcessDto;
import com.sunsheen.mom.generate.service.FactoryModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * @author ws
 */
@Tag(name = "工厂模型")
@RestController
@RequestMapping("/factory-model")
@CheckHealth
public class FactoryModelController {

	@Resource
	private FactoryModelService factoryModelService;

    @Operation(summary = "获取工厂模型内容")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return factoryModelService.get(projectName, code);
    }

    @Log(msg = "新建工厂模型")
    @Operation(summary = "新建工厂模型")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return factoryModelService.create(addDto);
    }

    @Log(msg = "保存工厂模型")
    @Operation(summary = "保存工厂模型")
    @PostMapping("save")
    public Restful save(@RequestBody FactoryModelDto saveDto) {
        return factoryModelService.save(saveDto);
    }

    @Log(msg = "删除工厂模型")
    @Operation(summary = "删除工厂模型")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return factoryModelService.delete(projectName, code);
    }

    @Log(msg = "工厂模型重命名")
    @Operation(summary = "工厂模型重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody RenameDto renameDto) {
        return factoryModelService.rename(renameDto.getProjectName(), renameDto.getCode(), renameDto.getName());
    }

}



