package com.sunsheen.mom.system.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.system.api.IamFeignClient;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.service.PermissionTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class IamPermissionTypeServiceImpl implements PermissionTypeService {
    @Resource
    private IamFeignClient iamFeignClient;
    @Override
    public Restful<IamTypeDto> addType(IamTypeDto iamTypeDto) {
        DasResponse<IamTypeDto> response = iamFeignClient.addType(iamTypeDto).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("添加权限类型失败");
        }

        return Restful.okWithData(response.getData());
    }

    @Override
    public Restful<IamTypeDto> findTypeByCode(String code) {
        DasResponse<IamTypeDto> response = iamFeignClient.findTypeByCode(code).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("查询权限类型失败");
        }
        return Restful.okWithData(response.getData());
    }

    @Override
    public Restful<?> delTypeByCode(String code) {
        DasResponse response = iamFeignClient.delTypeByCode(code).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("删除权限类型失败");
        }
        return Restful.ok("删除权限类型成功");
    }
}
