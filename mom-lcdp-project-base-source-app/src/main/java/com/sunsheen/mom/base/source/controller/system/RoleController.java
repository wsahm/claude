package com.sunsheen.mom.base.source.controller.system;

import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.Role;
import com.sunsheen.mom.base.source.service.impl.RoleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author Administrator
 */
@RestController
@CrossOrigin
@RequestMapping(path = "/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;
    private Result result;


    /**
     * @return com.sunsheen.cn.mombr.common.util.Result || created at 2023/8/7 10:11
     * @author LQ
     * @Describe 根据用户账号获取用户的角色列表
     * @params [account]
     */
    @UserLoginToken
    @GetMapping("/list")
    public Result getHotResList(@RequestParam String account) {
        result = new Result();
        try {
            result = new Result();
            return result.setOk(roleService.getRoleListByUser(account));
        } catch (Exception e) {
            return result.setErr(e.getMessage());
        }
    }

    @UserLoginToken
    @GetMapping("/getRoleAll")
    public Result getRoleAll() {
        return roleService.getRoleAll();
    }

    @UserLoginToken
    @GetMapping("/isCodeExist")
    public Result isCodeExist(@RequestParam("code") String code) {
        return roleService.isCodeExist(code);
    }

    @UserLoginToken
    @PostMapping("/addRole")
    public Result addRole(@RequestBody Role role) {
        return roleService.addRole(role);
    }

    @UserLoginToken
    @DeleteMapping("/deleteRole")
    public Result deleteRoleById(@RequestBody List<String> idList) {
        return roleService.deleteRoleById(idList);
    }

    @UserLoginToken
    @PutMapping("/updateRole")
    public Result updateRole(@RequestBody Role role) {
        return roleService.updateRole(role);
    }

    @UserLoginToken
    @PostMapping("/addRoleModule")
    public Result addRoleModule(@RequestBody List<Map<String, String>> paramList) {
        return roleService.addRoleModule(paramList);
    }

    @UserLoginToken
    @DeleteMapping("/deleteRoleModule")
    public Result deleteRoleModule(@RequestBody List<Map<String, Object>> paramList) {
        return roleService.deleteRoleModule(paramList);
    }

    @UserLoginToken
    @DeleteMapping("/deleteRoleFuncModAll")
    public Result deleteRoleFuncModAll(@RequestParam("roleId") String roleId) {
        return roleService.deleteRoleFuncModAll(roleId);
    }

    @UserLoginToken
    @PostMapping("/addRoleFunc")
    public Result addRoleFunc(@RequestBody List<Map<String, String>> paramList) {
        return roleService.addRoleFunc(paramList);
    }

    @UserLoginToken
    @DeleteMapping("/deleteRoleFunc")
    public Result deleteRoleFunc(@RequestBody List<Map<String, Object>> paramList) {
        return roleService.deleteRoleFunc(paramList);
    }

    @UserLoginToken
    @PostMapping("/findByCondition")
    public Result findByCondition(@RequestBody Map<String, Object> paramMap) {
        return roleService.findByCondition(paramMap);
    }
}
