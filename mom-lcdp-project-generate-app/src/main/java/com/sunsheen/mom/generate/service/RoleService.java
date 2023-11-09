package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.role.RoleSaveDto;

public interface RoleService {

    Restful getAll(String projectName, String parentCode);

    Restful create(RoleSaveDto roleSaveDto);

    Restful update(RoleSaveDto roleSaveDto);

}
