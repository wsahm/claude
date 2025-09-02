package com.sunsheen.mom.system.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 权限类型
 */
public interface PermissionTypeService {
    /**
     * 新增权限类型
     * @param iamTypeDto
     * @return
     */
    Restful<IamTypeDto> addType(IamTypeDto iamTypeDto);
    /**
     * 根据code获取权限类型
     */
    Restful<IamTypeDto> findTypeByCode(String code);
    /**
     * 根据code删除权限类型
     */
    Restful<?> delTypeByCode(String code);
}
