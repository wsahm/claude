package com.sunsheen.mom.generate.service.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleCreateDto;

public interface RoleService {

    Restful getAll(String projectName, String sceneId);

    Restful create(RoleCreateDto roleCreateDto);

    Restful update(RoleCreateDto roleCreateDto);

}
