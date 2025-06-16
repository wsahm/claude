package com.sunsheen.mom.generate.controller.system;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.system.PermissionService;
import com.sunsheen.mom.system.pojo.PermissionGroupDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@Tag(name = "权限管理")
@RestController
@RequestMapping("/permission")
public class PermissionController {
    @Resource
    private PermissionService permissionService;

    @Operation(summary = "删除权限")
    @DeleteMapping
    public Restful<?> delPermission(@RequestParam("code") String code) {
        return permissionService.delPermission(code);
    }

    @Operation(summary = "新增权限")
    @PostMapping
    public Restful<?> addPermission(@RequestBody PermissionsDto dto) {
        return permissionService.addPermission(dto);
    }

    @Operation(summary = "获取全部权限类型")
    @GetMapping("/type/all")
    public Restful<?> findTypeAll() {
        return permissionService.findTypeAll();
    }
}
