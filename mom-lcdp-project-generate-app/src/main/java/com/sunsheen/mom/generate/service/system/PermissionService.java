package com.sunsheen.mom.generate.service.system;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;

import java.util.List;

public interface PermissionService {

    /**
     * 删除权限
     *
     * @param code
     * @return
     */
    Restful<?> delPermission(String code);

    /**
     * 新增权限
     * @param dto
     * @return
     */
    Restful<?> addPermission(PermissionsDto dto);

    /**
     * 获取全部权限类型
     * @return
     */
    Restful<List<IamTypeDto>> findTypeAll();

}
