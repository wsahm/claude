package com.sunsheen.mom.system.api;


import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.system.pojo.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * iam接口
 * @author ws
 */
@FeignClient(name = "iamApi", url = "${mom.iam.url}")
public interface IamFeignClient {

    @PostMapping(value = "/sso/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DasResponse> login(@RequestParam("account") String account, @RequestParam("password") String password, @RequestParam("authentication") String authentication);

    @GetMapping("/sso/default-source-id")
    ResponseEntity<DasResponse> getDefaultSourceId();

    @GetMapping("/system/public-key")
    ResponseEntity<DasResponse> getIamRsaPublicKey();

    @PutMapping("/token/renew")
    ResponseEntity<DasResponse> renew(@RequestHeader("das-access-token") String dasAccessToken, @RequestHeader("das-access-refresh-token") String dasAccessRefreshToken);

    @GetMapping("/navigation/find")
    ResponseEntity<DasResponse> getNavigationData(@RequestParam("type") String type, @RequestParam("account") String account);

    @PutMapping("/token/disabled")
    ResponseEntity<DasResponse> disabled(@RequestHeader("das-access-token") String dasAccessToken, @RequestHeader("das-access-refresh-token") String dasAccessRefreshToken);

    @GetMapping("/token/user")
    ResponseEntity<DasResponse> getUser(@RequestHeader("das-access-token") String dasAccessToken, @RequestHeader("das-access-refresh-token") String dasAccessRefreshToken);

    @GetMapping("/account/find/{id}")
    ResponseEntity<DasResponse> getUserById(@PathVariable("id") String id);

    /**
     * 根据code删除权限
     */
    @DeleteMapping(value = "/permission/delete-code/{code}")
    ResponseEntity<DasResponse> delPermission(@PathVariable("code") String code);

    /**
     * 根据code获取权限
     */
    @GetMapping(value = "/permission/find-code/{code}")
    ResponseEntity<DasResponse<PermissionsDto>> findPermissionByCode(@PathVariable("code") String code);

    /**
     * 添加权限
     */
    @PostMapping(value = "/permission/create")
    ResponseEntity<DasResponse> addPermissions(@RequestBody PermissionsDto permissionsDto);

    /**
     * 修改权限
     */
    @PostMapping(value = "/permission/update")
    ResponseEntity<DasResponse> updPermission(@RequestBody PermissionsDto permissionsDto);

    /**
     * 获取所有权限类型
     */
    @GetMapping(value = "/type/find-all")
    ResponseEntity<DasResponse<List<IamTypeDto>>> findTypeAll();

    /**
     * 权限类型添加
     *
     * @param iamTypeDto
     * @return
     */
    @PostMapping(value = "/type/add")
    ResponseEntity<DasResponse<IamTypeDto>> addType(@RequestBody IamTypeDto iamTypeDto);


    /**
     * 复制导航数据。会级联复制“类型、权限、角色权限”三种数据。
     *
     * @param fromType 类型code
     * @param toType   目标code，应用标识。
     * @param toName   目标名，应用名名。
     * @return
     */
    @PostMapping(value = "/navigation/copy")
    ResponseEntity<DasResponse<Boolean>> copyNavigation(@RequestParam(value = "fromType") String fromType,
                                                        @RequestParam(value = "toType") String toType, @RequestParam(value = "toName") String toName);

    /**
     * 根据权限类型查询权限树
     */
    @GetMapping(value = "/permission/find-tree")
    ResponseEntity<DasResponse<List<PermissionsDto>>> findPermissionByType(@RequestParam(value = "typeId") String typeId);

    /**
     * 根据code获取权限类型
     */
    @GetMapping(value = "/type/find-code/{code}")
    ResponseEntity<DasResponse<IamTypeDto>> findTypeByCode(@PathVariable("code") String code);

    /**
     * 根据code删除权限类型
     */
    @DeleteMapping(value = "/type/delete-code/{code}")
    ResponseEntity<DasResponse> delTypeByCode(@PathVariable("code") String code);

    /**
     * 根据code删除权限
     */
    @DeleteMapping(value = "/permission/delete-code-type/{code}/{typeCode}")
    ResponseEntity<DasResponse> delPermission(@PathVariable("code") String code,
                                              @PathVariable("typeCode") String typeCode);

    /**
     * 根据code获取权限
     */
    @GetMapping(value = "/permission/find-code-type/{code}/{typeCode}")
    ResponseEntity<DasResponse<PermissionsDto>> findPermissionByCode(@PathVariable("code") String code,
                                                                     @PathVariable("typeCode") String typeCode);
    /**
     * 添加角色权限关联关系
     */
    @PostMapping(value = "/role/bind-add")
    ResponseEntity<DasResponse> addRolePermission(@RequestBody RolePermissionDto rolePermissionDto);
    /**
     * 从Token获取用户信息
     */
    @GetMapping(value = "/token/user")
    ResponseEntity<DasResponse<IamAccountDto>> findUserByToken(@RequestHeader("das-access-token") String token,
                                                               @RequestHeader("das-access-refresh-token") String refreshToken);

    /**
     * 获取类型下全部权限
     */
    @GetMapping(value = "/permission/find-all")
    DasResponse<List<PermissionsDto> > findAllPermission(@RequestParam("typeId") String typeId);
    /**
     * 获取类型下全部权限
     */
    @GetMapping(value = "/permission/codes-by-account-and-type")
    DasResponse<List<String>> codesByAccountAndType(@RequestParam("account") String account, @RequestParam("type") String type);

    /**
     * 根据TypeName查询权限列表
     */
    @GetMapping("/permission/find-permissions-by-typename")
    DasResponse<List<PermissionMenuDto>> findPermissionsByTypeName(@RequestParam("typeCode") String typeCode);

    @PostMapping("/permission/save-permissions")
    DasResponse<?> savePermissionsByTypeName(@RequestBody PermissionBatchSaveDto permissionBatchSaveDto);

    @GetMapping("/role/codes-by-account")
    DasResponse<List<String>> getCodesByAccount(@RequestParam("account") String account);

}
