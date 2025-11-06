package com.sunsheen.mom.generate.controller.project.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;
import com.sunsheen.mom.generate.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "角色")
@RestController
@RequestMapping("object/role")
@CheckHealth
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @Operation(summary = "获取角色数据信息")
    @GetMapping("all")
    public Restful getAll(@RequestParam("projectName") String projectName, @RequestParam("parentCode") String parentCode) {
        return roleService.getAll(projectName, parentCode);
    }

    @Operation(summary = "创建角色")
    @PostMapping("create")
    public Restful create(@RequestBody RoleDto roleSaveDto) {
        return roleService.create(roleSaveDto);
    }

    @Operation(summary = "修改角色")
    @PutMapping("update")
    public Restful update(@RequestBody RoleDto roleSaveDto) {
        return roleService.update(roleSaveDto);
    }

    @Operation(summary = "查询此角色所有的关联关系")
    @GetMapping("reference")
    public Restful findReference(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return roleService.findReference(projectName, code);
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("delete")
    public Restful delete(@RequestBody RoleDto roleDto) {
        return roleService.delete(roleDto.getProjectName(), roleDto.getCode(), roleDto.getReference());
    }

    @Operation(summary = "查询资源库中的角色")
    @GetMapping("/list-base-source")
    public Restful<?> listBaseSource() {
        return roleService.listBaseSource();
    }
}
