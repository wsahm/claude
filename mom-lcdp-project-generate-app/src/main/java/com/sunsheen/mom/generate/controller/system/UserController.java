package com.sunsheen.mom.generate.controller.system;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.system.UserService;
import com.sunsheen.mom.system.pojo.IamLoginDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserService userService;

    @Operation(summary = "登录")
    @GetMapping("/login")
    public Restful<IamLoginDto> login(@RequestParam("account") String account,
                                      @RequestParam("password") String password, HttpServletResponse response) {
        return userService.login(account, password, response);
    }

    @Operation(summary = "登出")
    @GetMapping("/logout")
    public Restful<?> logout(HttpServletRequest request) {
        return userService.logout(request);
    }

    @Operation(summary = "刷新token")
    @GetMapping(value = "/refresh", produces = MediaType.APPLICATION_JSON_VALUE)
    public Restful<?> refresh(HttpServletResponse response) {
        return userService.refresh(response);
    }

    @Operation(summary = "获取公钥")
    @GetMapping("/get-public-key")
    public Restful<?> getPublicKey() {
        return userService.getPublicKey();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/get-user-info")
    public Restful<?> getUserInfo() {
        return userService.getUserInfo();
    }
}
