package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;

public interface RoleService {

    Restful getAll(String projectName, String parentCode);

    Restful create(RoleDto roleSaveDto);

    Restful update(RoleDto roleSaveDto);

    Restful findReference(String projectName, String code);
}
