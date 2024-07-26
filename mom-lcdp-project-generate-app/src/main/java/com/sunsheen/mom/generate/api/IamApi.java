package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.generate.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.dto.iam.RolePermissionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type DasIamApi
 */
@FeignClient(name = "das-iam", url = "EMPTY")
public interface IamApi {
    /**
     * 权限类型添加
     *
     * @param iamTypeDto
     * @return
     */
    @PostMapping(value = "/type/add")
    ResponseEntity<DasResponse<IamTypeDto>> addType(URI uri, @RequestBody IamTypeDto iamTypeDto);

    /**
     * 根据code查询所有权限
     *
     * @return
     */
    @GetMapping(value = "/permission/find-tree")
    ResponseEntity<DasResponse<List<PermissionsDto>>> findPermissionByType(URI uri, @RequestParam(value = "typeId") String typeId);

    /**
     * 根据code获取权限类型
     */
    @GetMapping(value = "/type/find-code/{code}")
    ResponseEntity<DasResponse<IamTypeDto>> findTypeByCode(URI uri, @PathVariable("code") String code);

    /**
     * 根据code删除权限
     */
    @DeleteMapping(value = "/permission/delete-code/{code}")
    ResponseEntity<DasResponse> delPermission(URI uri, @PathVariable("code") String code);


    /**
     * 根据code获取权限
     */
    @GetMapping(value = "/permission/find-code/{code}")
    ResponseEntity<DasResponse<PermissionsDto>> findPermissionByCode(URI uri, @PathVariable("code") String code);


    /**
     * 根据code获取权限
     */
    @DeleteMapping(value = "/type/delete-code/{code}")
    ResponseEntity<DasResponse> delTypeByCode(URI uri, @PathVariable("code") String code);

    /**
     * 根据code添加权限
     */
    @PostMapping(value = "/permission/create")
    ResponseEntity<DasResponse> addPermissions(URI uri, @RequestBody PermissionsDto permissionsDto);

    /**
     * 根据code添加权限
     */
    @PostMapping(value = "/role/bind-add")
    ResponseEntity<DasResponse> addRolePermission(URI uri, @RequestBody RolePermissionDto rolePermissionDto);

    /**
     * 根据code添加权限
     */
    @PostMapping(value = "/permission/update")
    ResponseEntity<DasResponse> updPermission(URI uri, @RequestBody PermissionsDto permissionsDto);

    /**
     * 根据code添加权限
     */
    @GetMapping(value = "/token/user")
    ResponseEntity<DasResponse<IamAccountDto>> findUserByToken(URI uri, @RequestHeader("das-access-token") String token, @RequestHeader("das-access-refresh-token") String refreshToken);


}
