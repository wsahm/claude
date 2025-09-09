package com.sunsheen.mom.system.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.pojo.RolePermissionDto;

import java.util.List;

/**
 * 权限相关
 * @author ws
 */
public interface SystemPermissionService {
    /**
     * 根据code获取权限
     * @param code
     * @return
     */
    Restful<PermissionsDto> findPermissionByCode(String code);

    /**
     * 删除权限
     * @param code
     * @return
     */
    Restful<?> delPermission(String code);

    /**
     * 新增权限
     * @param permissionsDto
     * @return
     */
    Restful<?> addPermission(PermissionsDto permissionsDto);

    /**
     * 修改
     * @param permissionsDto
     * @return
     */
    Restful<?> updPermission(PermissionsDto permissionsDto);

    /**
     * 获取全部权限类型
     * @return
     */
    Restful<List<IamTypeDto>> findTypeAll();

    /**
     * 根据权限类型查询权限树
     * @param code
     * @return
     */
    Restful<List<PermissionsDto>> findPermissionByType(String code);
    /**
     * 获取类型id下全部权限
     */
    Restful<List<PermissionsDto>> findAllPermission(String typeId);
    /**
     * 获取用户在指定类型下全部权限
     */
    Restful<List<String>> codesByAccountAndType(String account, String type);
    /**
     * 添加权限
     * @param permissionsDto
     * @return
     */
    Restful<Boolean> addPermissions(PermissionsDto permissionsDto);
    /**
     * 添加角色权限关联关系
     */
    Restful<Boolean> addRolePermission(RolePermissionDto rolePermissionDto);

    Restful<PermissionsDto> findPermissionByCode(String code, String typeCode);

    Restful<Boolean> delPermission(String code, String typeCode);

}
