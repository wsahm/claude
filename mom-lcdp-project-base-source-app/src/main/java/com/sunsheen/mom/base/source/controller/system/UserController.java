package com.sunsheen.mom.base.source.controller.system;


import com.sunsheen.mom.base.source.annotation.UserLoginToken;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.service.system.UserService;

import jakarta.servlet.http.HttpServletResponse;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping(path = "/api/user")
public class UserController {
    @Autowired
    private UserService userService;


    @UserLoginToken
    @GetMapping("/isAccountExist")
    public Result isAccountExist(@RequestParam("account") String account) {
        return userService.isAccountExist(account);
    }

    @UserLoginToken
    @PostMapping("/addUser")
    public Result addUser(@RequestBody User user) {
        return userService.addUser(user);
    }

    @UserLoginToken
    @PutMapping("/uploadUsericon")
    public Result uploadUsericon(@RequestParam("userid") String userid, @RequestParam("usericon") MultipartFile usericon) {
        return userService.uploadUsericon(userid, usericon);
    }

    @UserLoginToken
    @GetMapping("/getUsericon")
    public void getUsericon(@RequestParam("usericon") String usericon, HttpServletResponse resp) throws IOException {
        userService.getUsericon(usericon, resp);
    }

    @UserLoginToken
    @DeleteMapping("/deleteUser")
    public Result deleteUserByUserid(@RequestBody List<String> idList) {
        return userService.deleteUserByUserid(idList);
    }

    @UserLoginToken
    @PutMapping("/updateUser")
    public Result updateUser(@RequestBody User user) {
        return userService.updateUser(user);
    }

    @UserLoginToken
    @PutMapping("/resetUserPassword")
    public Result resetUserPassword(@RequestParam("userid") String userid) {
        return userService.resetUserPassword(userid);
    }

    @UserLoginToken
    @PostMapping("/addUserRole")
    public Result addUserRole(@RequestBody Map<String, Object> paramMap) {
        return userService.addUserRole(paramMap);
    }

    @UserLoginToken
    @DeleteMapping("/deleteUserRole")
    public Result deleteUserRole(@RequestBody Map<String, Object> paramMap) {
        return userService.deleteUserRole(paramMap);
    }

    @UserLoginToken
    @PostMapping("/findByCondition")
    public Result findByCondition(@RequestBody Map<String, Object> paramMap) {
        return userService.findByCondition(paramMap);
    }
}
