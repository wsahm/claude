package com.sunsheen.mom.generate.controller.project.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataDto;
import com.sunsheen.mom.generate.service.DataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据对象")
@RestController
@RequestMapping("object/data")
@CheckHealth
public class DataController {

    private final DataService dataService;

    public DataController(DataService dataService) {
        this.dataService = dataService;
    }

    @Operation(summary = "获取指定物质编码下的所有数据对象")
    @GetMapping("all")
    public Restful getAll(@RequestParam("projectName") String projectName, @RequestParam("parentCode") String parentCode) {
        return dataService.getAll(projectName, parentCode);
    }

    @ValidatorLock
    @Operation(summary = "创建数据对象")
    @PostMapping("create")
    public Restful create(@RequestBody DataDto dataSaveDto) {
        return dataService.create(dataSaveDto);
    }

    @ValidatorLock
    @Operation(summary = "修改数据对象")
    @PutMapping("update")
    public Restful update(@RequestBody DataDto dataSaveDto) {
        return dataService.update(dataSaveDto);
    }

    @Operation(summary = "查询此数据对象所有的关联关系")
    @GetMapping("reference")
    public Restful findReference(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return dataService.findReference(projectName, code);
    }

    @ValidatorLock
    @Operation(summary = "删除数据对象")
    @DeleteMapping("delete")
    public Restful delete(@RequestBody DataDto dataDto) {
        return dataService.delete(dataDto.getProjectName(), dataDto.getCode(), dataDto.getReference());
    }
}
