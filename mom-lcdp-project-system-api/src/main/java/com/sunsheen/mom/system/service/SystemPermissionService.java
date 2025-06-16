package com.sunsheen.mom.system.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;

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

}
