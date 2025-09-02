package com.sunsheen.mom.system.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.system.api.IamFeignClient;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import com.sunsheen.mom.system.pojo.RolePermissionDto;
import com.sunsheen.mom.system.service.SystemPermissionService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class IamSystemPermissionServiceImpl implements SystemPermissionService {
    @Resource
    private IamFeignClient iamFeignClient;

    @Override
    public Restful<PermissionsDto> findPermissionByCode(String code) {
        ResponseEntity<DasResponse<PermissionsDto>> entity = iamFeignClient.findPermissionByCode(code);
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("获取权限信息失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("获取权限信息失败，" + entity.getBody().getMsg());
        }
        return Restful.ok("", entity.getBody().getData());
    }

    @Override
    public Restful<?> delPermission(String code) {
        ResponseEntity<DasResponse> entity = iamFeignClient.delPermission(code);
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("删除权限信息失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("删除权限信息失败，" + entity.getBody().getMsg());
        }
        return Restful.ok("删除成功");
    }

    @Override
    public Restful<?> addPermission(PermissionsDto permissionsDto) {
        ResponseEntity<DasResponse> entity = iamFeignClient.addPermissions(permissionsDto);
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("新增权限信息失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("新增权限信息失败，" + entity.getBody().getMsg());
        }
        return Restful.ok("新增成功");
    }

    @Override
    public Restful<?> updPermission(PermissionsDto permissionsDto) {
        ResponseEntity<DasResponse> entity = iamFeignClient.updPermission(permissionsDto);
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("修改权限信息失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("修改权限信息失败，" + entity.getBody().getMsg());
        }
        return Restful.ok("修改成功");
    }

    @Override
    public Restful<List<IamTypeDto>> findTypeAll() {
        ResponseEntity<DasResponse<List<IamTypeDto>>> entity = iamFeignClient.findTypeAll();
        if (!entity.getStatusCode().is2xxSuccessful() || Objects.isNull(entity.getBody())) {
            return Restful.error("获取权限类型失败");
        }
        if (!entity.getBody().getStatus()) {
            return Restful.error("获取权限类型失败，" + entity.getBody().getMsg());
        }
        return Restful.ok("", entity.getBody().getData());
    }

    @Override
    public Restful<List<PermissionsDto>> findPermissionByType(String code) {
        DasResponse<List<PermissionsDto>> response = iamFeignClient.findPermissionByType(code).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("获取权限失败，请检查IAM系统");
        }
        return Restful.okWithData(response.getData());
    }

    @Override
    public Restful<List<PermissionsDto>> findAllPermission(String typeId) {
        DasResponse<List<PermissionsDto>> response = iamFeignClient.findAllPermission(typeId);
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("获取权限失败，请检查IAM系统");
        }
        return Restful.okWithData(response.getData());
    }

    @Override
    public Restful<List<String>> codesByAccountAndType(String account, String type) {
        DasResponse<List<String>> response = iamFeignClient.codesByAccountAndType(account, type);
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("获取权限失败，请检查IAM系统");
        }
        return Restful.okWithData(response.getData());
    }


    @Override
    public Restful<Boolean> addPermissions(PermissionsDto permissionsDto) {
        DasResponse<?> response = iamFeignClient.addPermissions(permissionsDto).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("添加权限失败，请检查IAM系统");
        }
        return Restful.ok("添加权限成功");
    }


    @Override
    public Restful<Boolean> addRolePermission(RolePermissionDto rolePermissionDto) {
        DasResponse<?> response = iamFeignClient.addRolePermission(rolePermissionDto).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("添加角色权限关联关系失败，请检查IAM系统");
        }
        return Restful.ok("添加角色权限关联关系权限成功");
    }

    @Override
    public Restful<PermissionsDto> findPermissionByCode(String code, String typeCode) {
        DasResponse<PermissionsDto> response = iamFeignClient.findPermissionByCode(code, typeCode).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("获取权限失败，请检查IAM系统");
        }
        return Restful.okWithData(response.getData());
    }

    @Override
    public Restful<Boolean> delPermission(String code, String typeCode) {
        DasResponse response = iamFeignClient.delPermission(code, typeCode).getBody();
        if (Objects.isNull(response) || !response.getStatus()) {
            return Restful.error("删除权限失败，请检查IAM系统");
        }
        return Restful.ok("删除权限成功");
    }
}
