package com.sunsheen.mom.system.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.system.api.IamFeignClient;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.pojo.RolePermissionDto;
import com.sunsheen.mom.system.service.PermissionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class IamPermissionServiceImpl implements PermissionService {
    @Resource
    private IamFeignClient iamFeignClient;


}
