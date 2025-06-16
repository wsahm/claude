package com.sunsheen.mom.generate.service.system;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.system.pojo.IamLoginDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface UserService {
    /**
     * 登录
     *
     * @param account
     * @param password
     * @param response
     * @return
     */
    Restful<IamLoginDto> login(String account, String password, HttpServletResponse response);

    /**
     * 登出
     * @return
     */
    Restful<?> logout(HttpServletRequest request);

    /**
     * 刷新token
     *
     * @param request
     * @param response
     * @return
     */
    Restful<?> refresh(HttpServletResponse response);

    /**
     * 获取公钥
     * @return
     */
    Restful<?> getPublicKey();
    /**
     * 获取用户信息
     * @param request
     * @return
     */
    Restful<?> getUserInfo();
}
