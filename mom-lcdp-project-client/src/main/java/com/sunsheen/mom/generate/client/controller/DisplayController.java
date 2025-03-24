package com.sunsheen.mom.generate.client.controller;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.json.JSONUtil;
import com.sunsheen.mom.generate.client.pojo.dto.StBase64UserDto;
import com.sunsheen.mom.generate.client.service.DisplayService;
import com.sunsheen.mom.generate.client.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 页面转发控制器
 */
@Controller
public class DisplayController {

    private final Logger logger = LoggerFactory.getLogger(DisplayController.class);

    private final UserService userService;

    private final DisplayService displayService;

    public DisplayController(UserService userService, DisplayService displayService) {
        this.userService = userService;
        this.displayService = displayService;
    }

    @GetMapping("login")
    public String login(@RequestHeader(value = "jtoken", required = false) String jtoken) {
        logger.info("jtoken解码前:" + jtoken);
        jtoken = Base64.decodeStr(jtoken, CharsetUtil.CHARSET_UTF_8);
        logger.info("jtoken解码后:" + jtoken);
        jtoken = jtoken.substring(jtoken.indexOf("}") + 1);
        jtoken = jtoken.substring(0, jtoken.indexOf("}") + 1);
        logger.info("jtoken截取后:" + jtoken);
        StBase64UserDto stBase64UserDto = JSONUtil.toBean(jtoken, StBase64UserDto.class);
        logger.info("jtoken截取后获取用户:" + stBase64UserDto.getUserId());
        String iamToken = userService.loginIam(stBase64UserDto.getUserId());
        String redirectUrl = displayService.getRedirectUrl();
        logger.info("redirect:" + redirectUrl + "?token=" + iamToken);
        //http登录,去iam拿登录后的咱们系统的token
        return "redirect:" + redirectUrl + "?token=" + iamToken;
    }

    @GetMapping("no-secret-login")
    public String noSecretLogin(@RequestHeader(value = "jtoken", required = false) String jtoken) {
        logger.info("jtoken解码前:" + jtoken);
        jtoken = Base64.decodeStr(jtoken, CharsetUtil.CHARSET_UTF_8);
        logger.info("jtoken解码后:" + jtoken);
        jtoken = jtoken.substring(jtoken.indexOf("}") + 1);
        jtoken = jtoken.substring(0, jtoken.indexOf("}") + 1);
        logger.info("jtoken截取后:" + jtoken);
        StBase64UserDto stBase64UserDto = JSONUtil.toBean(jtoken, StBase64UserDto.class);
        logger.info("jtoken截取后获取用户:" + stBase64UserDto.getUserId());

        String iamToken = userService.noSecretLogin(stBase64UserDto.getUserId());
        //http登录,去iam拿登录后的咱们系统的token
        String redirectUrl = displayService.getRedirectUrl();
        logger.info("redirect:" + redirectUrl + "?token=" + iamToken);
        //http登录,去iam拿登录后的咱们系统的token
        return "redirect:" + redirectUrl + "?token=" + iamToken;
    }
}