package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.Role;
import com.sunsheen.mom.design.pojo.entity.SystemRoleModuleRelation;

import java.util.List;

public interface RoleService {

    List<Role> getAllRoles();

    // 保存角色信息和权限关联数据
    Role save(Role role, List<String> permissions, List<String> modules);

    // 保存角色信息，若角色存在，则覆盖保存
    Role saveRole(Role role);

    // 删除角色信息
    void deleteRole(Integer id);

    SystemRoleModuleRelation saveRolePermission(SystemRoleModuleRelation relation);

    List<Role> getBusinessRoles();

    List<SystemRoleModuleRelation> importRoleModulePermissions(String roleName, String roleCode, List<String> modules, List<String> permissions);

    // 依据角色id获取角色信息
    Role getRoleById(Integer id);

    // 根据 project_id 获取角色列表
    List<Role> getRolesByProjectId(String projectId);
}