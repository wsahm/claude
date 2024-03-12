package com.sunsheen.mom.generate.api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.sunsheen.mom.generate.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.pojo.dto.iam.IamDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionGroupDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionGroupPermissionDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type DasIamApi
 */
@FeignClient(name = "das-iam", url = "${mom.iam.url}")
public interface IamApi {

    @GetMapping(value = "/das-iam/external/get-jwtpayload")
    ResponseEntity<String> getPayload(@RequestHeader("Authorization") String token);

    /**
     * 权限类型添加
     *
     * @param iamDto
     * @return
     */
    @PutMapping(value = "/das-iam/type/add")
    ResponseEntity<DasResponse> addRoleType(@RequestBody IamDto iamDto);

    /**
     * 根据code删除权限类型
     */
    @DeleteMapping(value = "/das-iam/type/{code}")
    ResponseEntity<DasResponse> delRoleType(@PathVariable("code") String code);

    /**
     * 根据code获取权限类型
     */
    @GetMapping(value = "/das-iam/type/{code}")
    ResponseEntity<DasResponse> getRoleTypeByCode(@PathVariable("code") String code);

    /**
     * 根据code删除权限
     */
    @DeleteMapping(value = "/das-iam/permissions/{code}")
    ResponseEntity<DasResponse> delPermissions(@PathVariable("code") String code);

    /**
     * 根据code添加权限
     */
    @PutMapping(value = "/das-iam/external/permission/add")
    ResponseEntity<DasResponse> addPermissions(@RequestBody PermissionsDto permissionsDto);
    
    /**
     * 添加权限组
     */
    @PostMapping("/das-iam/external/permission-group/add")
    ResponseEntity<DasResponse> addPermissionGroups(@RequestBody PermissionGroupDto permissionGroupDto);
    
    @PutMapping("/das-iam/external/permission-group-permission/add")
    ResponseEntity<DasResponse> addPermissionGroupPermission(@RequestBody PermissionGroupPermissionDto permissionGroupPermissionDto);

}
