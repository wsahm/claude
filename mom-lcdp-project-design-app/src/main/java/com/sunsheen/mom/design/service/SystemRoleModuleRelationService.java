package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.entity.SystemRoleModuleRelation;

import java.util.List;

public interface SystemRoleModuleRelationService {

    /**
     * 获取所有数据
     * @return 数据列表
     */
    List<SystemRoleModuleRelation> getAll();

    /**
     * 根据角色ID查找模块ID
     * @param roleId 角色ID
     * @return 模块ID列表
     */
    List<String> findModuleIdsByRoleId(Integer roleId);

    /**
     * 判断角色ID和模块ID是否同时存在
     * @param roleId 角色ID
     * @param moduleId 模块ID
     * @return 是否存在
     */
    boolean existsByRoleIdAndModuleId(Integer roleId, String moduleId);

    // 获取角色id的数据列表
    List<Long> getRoleIds();
}