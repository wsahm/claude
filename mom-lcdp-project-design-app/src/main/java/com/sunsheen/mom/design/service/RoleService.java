package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.Role;
import com.sunsheen.mom.design.pojo.entity.SystemRoleModuleRelation;

import java.util.List;

public interface RoleService {

    List<Role> getAllRoles();

    Role saveRole(Role role, List<String> permissions, List<String> modules);

    SystemRoleModuleRelation saveRolePermission(SystemRoleModuleRelation relation);

    List<Role> getBusinessRoles();

    List<SystemRoleModuleRelation> importRoleModulePermissions(String roleName, String roleCode, List<String> modules, List<String> permissions);
}