package com.sunsheen.mom.base.source.controller;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.service.AssembleComponentService;
import com.sunsheen.mom.common.pojo.Restful;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "服务组件管理")
@RestController
@RequestMapping("/assemble")
@RequiredArgsConstructor
public class AssembleComponentController {
    private final AssembleComponentService assembleComponentService;

    @GetMapping("/find-all")
    public Restful<?> findAll() {
        return assembleComponentService.findAll();
    }

    @Operation(summary = "分页查询所有的服务组件")
    @GetMapping("/find")
    public Restful<?> find(ComponentLimitDto limitDto) {
        return assembleComponentService.find(limitDto);
    }

    @Operation(summary = "根据id查询服务组件详情")
    @GetMapping("/find-details/{id}")
    public Restful<?> findById(@PathVariable("id") String id) {
        return assembleComponentService.findById(id);
    }
    @Operation(summary = "编辑")
    @PutMapping("/update")
    public Restful<?> edit(@RequestParam("id") String id, @RequestParam(value = "name", required = false) String name, @RequestParam(value = "description", required = false) String description) {
        return assembleComponentService.edit(id, name, description);
    }

    @Operation(summary = "服务分类树")
    @GetMapping("/tree")
    public Restful<?> tree(TreeQueryParams params) {
        return assembleComponentService.tree(params);
    }

}
