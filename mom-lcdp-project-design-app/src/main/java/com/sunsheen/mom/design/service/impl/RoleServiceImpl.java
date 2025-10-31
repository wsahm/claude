package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.Role;
import com.sunsheen.mom.design.pojo.entity.SystemRoleModuleRelation;
import com.sunsheen.mom.design.repository.RoleRepository;
import com.sunsheen.mom.design.repository.SystemRoleModuleRelationRepository;
import com.sunsheen.mom.design.service.RoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private SystemRoleModuleRelationRepository systemRoleModuleRelationRepository;

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public Role save(Role role) {
        // 保存角色信息
        return roleRepository.save(role);
    }

    @Override
    public Role saveRole(Role role) {
        // 检查角色是否存在
        if (role.getId() != 0 && roleRepository.existsById(role.getId())) { 
            // 存在则覆盖保存
            Role existingRole = roleRepository.findById(role.getId()).orElseThrow(() -> new RuntimeException("角色不存在"));
            existingRole.setName(role.getName());
            existingRole.setCode(role.getCode());
            existingRole.setDescription(role.getDescription());
            existingRole.setType(role.getType());
            role = existingRole;
        }
        return roleRepository.save(role);
    }

    // 删除角色信息
    @Transactional
    @Override
    public void deleteRole(Integer id) {
        roleRepository.deleteById(id);
        // 删除角色的关系模块
        systemRoleModuleRelationRepository.deleteByRoleId(id);
    }

    @Override
    public SystemRoleModuleRelation saveRolePermission(SystemRoleModuleRelation relation) {
        return systemRoleModuleRelationRepository.save(relation);
    }

    @Override
    public List<Role> getBusinessRoles() {
        return roleRepository.findByType(0);
    }

    @Override
    public List<SystemRoleModuleRelation> importRoleModulePermissions(String roleName, String roleCode, List<String> modules, List<String> permissions) {
        // 1. 检查角色是否存在
        Role role = roleRepository.findByCode(roleCode).orElseGet(() -> {
            Role newRole = new Role();
            newRole.setName(roleName);
            newRole.setCode(roleCode);
            return roleRepository.save(newRole);
        });

//        System.out.println(role);
//        System.out.println(modules);
//        System.out.println(permissions);

        // 2. 获取角色模块关系表的所有数据
        List<SystemRoleModuleRelation> allRelations = systemRoleModuleRelationRepository.findAll();

        //System.out.println(allRelations);
        return allRelations;
    }

    // 根据角色id获取角色信息
    @Override
    public Role getRoleById(Integer id) {
        //System.out.println("RoleServiceImpl::getRoleIds");
        return roleRepository.findById(id).orElseThrow(() -> new RuntimeException("角色不存在"));
    }

    @Override
    public List<Role> getRolesByProjectId(String projectId) {
        return roleRepository.findByProjectId(projectId);

    }
}