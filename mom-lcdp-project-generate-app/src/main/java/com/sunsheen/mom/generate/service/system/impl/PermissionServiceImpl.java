package com.sunsheen.mom.generate.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.system.PermissionService;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.service.SystemPermissionService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class PermissionServiceImpl implements PermissionService {
    @Resource
    private SystemPermissionService systemPermissionService;
    @Value("${mom.navigation.menu-list:''}")
    private String typeCodes;

    @Override
    public Restful<?> delPermission(String code) {
        return systemPermissionService.delPermission(code);
    }

    @Override
    public Restful<?> addPermission(PermissionsDto dto) {
        List<String> types = new ArrayList<>(Arrays.asList(typeCodes.split(",")));
        List<IamTypeDto> list = findTypeAll().getData().stream().filter(item -> types.contains(item.getCode())).toList();
        StringBuilder msg = new StringBuilder();
        for (IamTypeDto iamTypeDto : list) {
            try {
                PermissionsDto copyPermissionsDto = BeanUtil.copyProperties(dto, PermissionsDto.class);
                copyPermissionsDto.setType(iamTypeDto);
                Restful<?> restful = systemPermissionService.addPermission(copyPermissionsDto);
                if (!restful.isSuccess()) {
                    msg.append("添加应用:[").append(iamTypeDto.getName()).append("]的权限时报错").append(":").append(restful.getMsg()).append(";");
                }
            }catch (Exception e) {
                msg.append("添加应用:[").append(iamTypeDto.getName()).append("]的权限时报错").append(":").append(e.getMessage()).append(";");
            }
        }
        if (!msg.isEmpty()) {
            return Restful.error(msg.toString());
        }
        return Restful.ok("添加权限成功");
    }

    @Override
    public Restful<List<IamTypeDto>> findTypeAll() {
        return systemPermissionService.findTypeAll();
    }
}
