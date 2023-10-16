package com.sunsheen.mom.generate.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleCreateDto;
import com.sunsheen.mom.generate.service.ObjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "场景下的对象属性操作")
@RestController
@RequestMapping("object")
public class ObjectController {

    private final ObjectService objectService;

    public ObjectController(ObjectService objectService) {
        this.objectService = objectService;
    }

    @Operation(summary = "获取角色数据信息")
    @GetMapping("role/all")
    public Restful getRole(@RequestParam String projectName, @RequestParam String fullPath) {
        return objectService.getRoleAll(projectName, fullPath);
    }

    @Operation(summary = "创建角色")
    @PostMapping("role/create")
    public Restful createRole(@RequestBody RoleCreateDto roleCreateDto) {
        return objectService.createRole(roleCreateDto);
    }

    @Operation(summary = "修改角色")
    @PutMapping("role/update")
    public Restful updateRole(@RequestBody RoleCreateDto roleCreateDto) {
        return objectService.updateRole(roleCreateDto);
    }
}
