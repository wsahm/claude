package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.base.source.service.DataModelService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据模型管理")
@RestController
@RequestMapping("/data/model")
public class DataModelController {
    @Resource
    private DataModelService dataModelService;

    @GetMapping("/list")
    public Restful list() {
        return dataModelService.list();
    }

    @Operation(summary = "分页查询数据模型")
    @GetMapping("/find-page")
    public Restful<?> findPage(ComponentLimitDto limitDto) {
        return dataModelService.findPage(limitDto);
    }

    @Operation(summary = "查询树结构")
    @GetMapping("/tree")
    public Restful<?> tree(TreeQueryParams params) {
        return dataModelService.tree(params);
    }

    @Operation(summary = "根据id查询")
    @GetMapping("/find-detail/{id}")
    public Restful<?> findById(@PathVariable("id") String id) {
        return dataModelService.findById(id);
    }

    @Operation(summary = "编辑数据模型")
    @PatchMapping("/edit")
    public Restful<?> editDataModel(@RequestBody ResourceVo vo) {
        return dataModelService.editDataModel(vo);
    }
}
