/**
 *
 */
package com.sunsheen.mom.navigation.controller;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.jfids.das.spring.common.Const;
import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.iam.client.IAM;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.navigation.api.IamApi;
import com.sunsheen.mom.navigation.pojo.IamLoginDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * 系统相关接口
 *
 * @author ZhengFan
 * @Date 2023年1月6日下午4:33:53
 * @Type DemoController
 */
@RestController
@RequestMapping("/system")
public class SystemController {

    private final Logger logger = LoggerFactory.getLogger(SystemController.class);

    @Autowired
    private IamApi iamApi;

    @Autowired
    private HttpServletRequest servletRequest;

    @Autowired
    private HttpServletResponse httpServletResponse;

    /**
     * 登录方法
     */
    @PostMapping(value = "login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Entity login(@RequestParam("account") String account, @RequestParam("password") String password) {
        try {
            if (!IAM.enabled()) {
                // IAM未启用时,直接返回
                return Entity.error();
            }
            String sourceId = iamApi.getDefaultSourceId().getData().toString();
            Entity entity = iamApi.login(account, password, sourceId);
            if (!entity.getStatus()) {
                return entity;
            }
            IamLoginDto iamLoginDto = BeanUtil.toBean(entity.getData(), IamLoginDto.class);
            httpServletResponse.setHeader("das-access-token", iamLoginDto.getToken());
            httpServletResponse.setHeader("das-access-refresh-token", iamLoginDto.getRefreshToken());
            return entity;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return Entity.error(e.getMessage());
        }

    }

    /**
     * 登出方法
     */
    @PostMapping(value = "logout", produces = MediaType.APPLICATION_JSON_VALUE)
    public Entity logout() {
        // 去除session
        servletRequest.getSession(true).removeAttribute(Const.HEARKEN_DAS_WEB_AUTHORIZED_KEY);
        // 退出登录,禁用jwt
        String token = JWTUtil.getWebToken(servletRequest);
        String refreshToken = JWTUtil.getRefreshToken(servletRequest);
        iamApi.disabled(token, refreshToken);
        // 因为本示例中index.html与login.html未放在static根目录下
        String ssoLogin = "login.html";
        Entity entity = Entity.ok(ssoLogin);
        return entity;
    }

    @GetMapping(value = "public-key", produces = MediaType.APPLICATION_JSON_VALUE)
    public Entity getPublicKey() {
        String publicKey = iamApi.getIamRsaPublicKey().getData().toString();
        return Entity.ok(publicKey);
    }

    @GetMapping(value = "check-token", produces = MediaType.APPLICATION_JSON_VALUE)
    public Entity checkToken(@RequestHeader("das-access-token") String token, @RequestHeader("das-access-refresh-token") String refreshToken) {
        Entity entity = iamApi.renew(token, refreshToken);
        if (!entity.getStatus()) {
            return entity;
        }
        IamLoginDto iamLoginDto = BeanUtil.toBean(entity.getData(), IamLoginDto.class);
        httpServletResponse.setHeader("das-access-token", iamLoginDto.getToken());
        httpServletResponse.setHeader("das-access-refresh-token", iamLoginDto.getRefreshToken());
        return Entity.ok("token校验成功");
    }

    @GetMapping("user")
    public Entity getUser() {
        String token = JWTUtil.getWebToken(servletRequest);
        JWTPayload jwtPayload = JWTUtil.parse(token);
        String id = jwtPayload.getId();
        Entity entity = iamApi.getUserById(id);
        return entity;
    }
}
