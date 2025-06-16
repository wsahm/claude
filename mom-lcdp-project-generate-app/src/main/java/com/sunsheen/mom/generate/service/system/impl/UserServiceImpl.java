package com.sunsheen.mom.generate.service.system.impl;

import com.sunsheen.jfids.das.spring.common.Const;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.service.system.UserService;
import com.sunsheen.mom.system.pojo.IamLoginDto;
import com.sunsheen.mom.system.service.SystemUserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    private SystemUserService systemUserService;

    @Override
    public Restful<IamLoginDto> login(String account, String password, HttpServletResponse response) {
        // 登录
        Restful<IamLoginDto> restful = systemUserService.login(account, password);
        // 失败直接返回
        if (!restful.isSuccess()) {
            return restful;
        }
        IamLoginDto iamLoginDto = restful.getData();
        // 设置token
        response.setHeader("das-access-token", iamLoginDto.getToken());
        response.setHeader("das-access-refresh-token", iamLoginDto.getRefreshToken());
        return restful;
    }

    @Override
    public Restful<?> logout(HttpServletRequest request) {
        String token = TokenUtil.getToken();
        String refreshToken = TokenUtil.getRefreshToken();
        // 去除session
        request.getSession(true).removeAttribute(Const.HEARKEN_DAS_WEB_AUTHORIZED_KEY);
        return systemUserService.logout(token, refreshToken);
    }

    @Override
    public Restful<?> refresh(HttpServletResponse response) {
        String token = TokenUtil.getToken();
        String refreshToken = TokenUtil.getRefreshToken();
        // 刷新
        Restful<IamLoginDto> restful = systemUserService.checkToken(token, refreshToken);
        // 失败直接退出
        if (!restful.isSuccess()) {
            return restful;
        }
        IamLoginDto iamLoginDto = restful.getData();
        // 设置token
        response.setHeader("das-access-token", iamLoginDto.getToken());
        response.setHeader("das-access-refresh-token", iamLoginDto.getRefreshToken());
        return restful;
    }

    @Override
    public Restful<?> getPublicKey() {
        return systemUserService.getPublicKey();
    }

    @Override
    public Restful<?> getUserInfo() {
        return systemUserService.getUserInfo(TokenUtil.getToken());
    }
}
