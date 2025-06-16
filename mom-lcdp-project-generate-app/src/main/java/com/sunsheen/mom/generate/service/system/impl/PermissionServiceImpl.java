package com.sunsheen.mom.generate.service.system.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.system.PermissionService;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.service.SystemPermissionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class PermissionServiceImpl implements PermissionService {
    @Resource
    private SystemPermissionService systemPermissionService;

    @Override
    public Restful<?> delPermission(String code) {
        return systemPermissionService.delPermission(code);
    }

    @Override
    public Restful<?> addPermission(PermissionsDto dto) {
        return systemPermissionService.addPermission(dto);
    }

    @Override
    public Restful<?> findTypeAll() {
        return systemPermissionService.findTypeAll();
    }
}
