package com.sunsheen.mom.generate.client.controller;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.CharsetUtil;
import com.sunsheen.mom.generate.client.service.DisplayService;
import com.sunsheen.mom.generate.client.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 页面转发控制器
 */
@Controller
public class DisplayController {

    private final UserService userService;

    private final DisplayService displayService;

    public DisplayController(UserService userService, DisplayService displayService) {
        this.userService = userService;
        this.displayService = displayService;
    }

    @GetMapping("login")
    public String login(@RequestHeader(value = "jtoken", required = false) String jtoken) {
        System.out.println("jtoken解码前:" + jtoken);
        jtoken = Base64.decodeStr(jtoken, CharsetUtil.CHARSET_UTF_8);
        System.out.println("jtoken解码后:" + jtoken);
        String iamToken = userService.loginIam(jtoken);
        String redirectUrl = displayService.getRedirectUrl();
        //http登录,去iam拿登录后的咱们系统的token
        return "redirect:" + redirectUrl + "?token=" + iamToken;
    }

    @GetMapping("no-secret-login")
    public String noSecretLogin(@RequestHeader(value = "jtoken", required = false) String jtoken) {
        System.out.println("jtoken解码前:" + jtoken);
        jtoken = Base64.decodeStr(jtoken, CharsetUtil.CHARSET_UTF_8);
        System.out.println("jtoken解码后:" + jtoken);
        String iamToken = userService.noSecretLogin(jtoken);
        //http登录,去iam拿登录后的咱们系统的token
        String redirectUrl = displayService.getRedirectUrl();
        //http登录,去iam拿登录后的咱们系统的token
        return "redirect:" + redirectUrl + "?token=" + iamToken;
    }
}