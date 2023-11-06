package com.sunsheen.mom.generate.service.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleSaveDto;

public interface RoleService {

    Restful getAll(String projectName, String code);

    Restful create(RoleSaveDto roleSaveDto);

    Restful update(RoleSaveDto roleSaveDto);

}
