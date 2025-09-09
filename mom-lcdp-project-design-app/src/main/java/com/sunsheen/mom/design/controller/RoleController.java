package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.design.pojo.entity.Role;
import com.sunsheen.mom.design.service.RoleService;

import java.util.HashMap;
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

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getAllRoles() {
        Map<String, Object> response = new HashMap<>(3);
        try {
            List<Role> roles = roleService.getAllRoles();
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
}