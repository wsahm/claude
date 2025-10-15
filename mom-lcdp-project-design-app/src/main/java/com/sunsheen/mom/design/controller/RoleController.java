package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.pojo.entity.Role;
import com.sunsheen.mom.design.pojo.entity.SystemRoleModuleRelation;
import com.sunsheen.mom.design.service.RoleService;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 角色查询
     * @param project_id 工厂id
     * @return 角色列表
     */
    @GetMapping("/list")
        public ResponseEntity<Map<String, Object>> getAllRoles(@RequestParam(name = "project_id") String project_id) {
        Map<String, Object> response = new LinkedHashMap<>(3);
        try {
//            List<Role> roles = roleService.getAllRoles();
            List<Role> roles = roleService.getRolesByProjectId(project_id);
            response.put("success", true);
            response.put("message", "角色数据获取成功");
            response.put("data", roles);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "角色数据获取失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/save")
    @Log(value = "保存角色和权限数据")
    public ResponseEntity<Map<String, Object>> save(@RequestBody Map<String, Object> requestBody) {
        Map<String, Object> response = new HashMap<>(3);
        try {
            // 1. 解析请求体
            System.out.println("解析请求体");
            Role role = new Role();
            role.setId((int) requestBody.get("id"));
            role.setName((String) requestBody.get("name"));
            role.setCode((String) requestBody.get("code"));
            role.setDescription((String) requestBody.get("description"));
            role.setType((Integer) requestBody.get("type"));
            role.setProjectId((String) requestBody.get("project_id"));

            List<String> permissions = (List<String>) requestBody.get("permissions");
            List<String> modules = (List<String>) requestBody.get("modules");

            // 2. 保存角色和权限数据
            System.out.println("保存角色和权限数据");
            Role savedRole = roleService.save(role, permissions, modules);

            // 3. 构造响应
            response.put("id", savedRole.getId());
            response.put("success", true);
            response.put("message", "角色和权限保存成功");
            response.put("data", savedRole);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "角色和权限保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/saveRole")
    @Log(value = "保存角色")
    public ResponseEntity<Map<String, Object>> saveRole(@RequestBody Role role) {
        Map<String, Object> response = new HashMap<>(3);
        try {
            Role savedRole = roleService.saveRole(role);
            response.put("success", true);
            response.put("message", "角色保存成功");
            response.put("data", savedRole);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "角色保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }   
    
    // 通过传入的id删除对应的角色
    @DeleteMapping("/deleteRole/{id}")
    public ResponseEntity<Map<String, Object>> deleteRole(@PathVariable("id") String id) {
        //System.out.println("RoleController::deleteRole"+id);
        Map<String, Object> response = new HashMap<>(3);
        // 验证ID格式
        if (id == null || id.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "角色ID不能为空");
            return ResponseEntity.badRequest().body(response);
        }
        try {
            //System.out.println("RoleController::deleteRole,id不为空");
            roleService.deleteRole(Integer.parseInt(id));       // 转换ID为整数
            response.put("success", true);
            response.put("message", "角色删除成功");
            response.put("data", true);
            return ResponseEntity.ok(response);
        }catch (Exception e) {
            response.put("success", false);
            response.put("message", "角色删除失败");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/savePermission")
    public ResponseEntity<Map<String, Object>> saveRolePermission(@RequestBody SystemRoleModuleRelation relation) {
        Map<String, Object> response = new HashMap<>(3);
        try {
            SystemRoleModuleRelation savedRelation = roleService.saveRolePermission(relation);
            response.put("success", true);
            response.put("message", "角色权限关联保存成功");
            response.put("data", savedRelation);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "角色权限关联保存失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/businessRoles")
    public ResponseEntity<Map<String, Object>> getBusinessRoles() {
        Map<String, Object> response = new HashMap<>(3);
        try {
            List<Role> roles = roleService.getBusinessRoles();
            response.put("success", true);
            response.put("message", "业务角色数据获取成功");
            response.put("data", roles);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "业务角色数据获取失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/importRoleModulePermissions")
    public ResponseEntity<Map<String, Object>> importRoleModulePermissions(@RequestBody Map<String, Object> requestBody) {
        Map<String, Object> response = new HashMap<>(3);
        try {
            // 1. 解析请求体
            String roleName = (String) requestBody.get("roleName");
            String roleCode = (String) requestBody.get("roleCode");
            //int roleId = (int) requestBody.get("roleId");
            List<String> modules = (List<String>) requestBody.get("modules");
            List<String> permissions = (List<String>) requestBody.get("permissions");

            // 2. 调用服务层处理导入逻辑
            List<SystemRoleModuleRelation> relations = roleService.importRoleModulePermissions(roleName, roleCode, modules, permissions);

            // 3. 构造响应
            response.put("success", true);
            response.put("message", "角色模块权限导入成功");
            response.put("data", relations);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "角色模块权限导入失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}