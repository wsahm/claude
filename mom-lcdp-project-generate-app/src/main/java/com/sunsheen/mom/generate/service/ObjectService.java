package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleCreateDto;

public interface ObjectService {

    Restful getRoleAll(String projectName, String fullPath);

    Restful createRole(RoleCreateDto roleCreateDto);

    Restful updateRole(RoleCreateDto roleCreateDto);
}
