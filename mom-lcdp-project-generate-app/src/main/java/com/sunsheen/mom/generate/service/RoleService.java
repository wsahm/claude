package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.RoleDto;

import java.util.List;

public interface RoleService {

    Restful getAll(String projectName, String parentCode);

    Restful create(RoleDto roleSaveDto);

    Restful update(RoleDto roleSaveDto);

    Restful findReference(String projectName, String code);

    Restful delete(String projectName, String code, List<String> reference);

    /**
     * 查询资源库中的角色
     * @return
     */
    Restful<?> listBaseSource();
}
