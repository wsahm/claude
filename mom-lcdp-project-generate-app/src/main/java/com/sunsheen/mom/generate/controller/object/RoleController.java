package com.sunsheen.mom.generate.controller.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleCreateDto;
import com.sunsheen.mom.generate.service.object.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "角色")
@RestController
@RequestMapping("object/role")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @Operation(summary = "获取角色数据信息")
    @GetMapping("all")
    public Restful getRole(@RequestParam String projectName, @RequestParam String parentId) {
        return roleService.getAll(projectName, parentId);
    }

    @Operation(summary = "创建角色")
    @PostMapping("create")
    public Restful createRole(@RequestBody RoleCreateDto roleCreateDto) {
        return roleService.create(roleCreateDto);
    }

    @Operation(summary = "修改角色")
    @PutMapping("update")
    public Restful updateRole(@RequestBody RoleCreateDto roleCreateDto) {
        return roleService.update(roleCreateDto);
    }
}
