package com.sunsheen.mom.system.api;


import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.system.pojo.IamTypeDto;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

}
