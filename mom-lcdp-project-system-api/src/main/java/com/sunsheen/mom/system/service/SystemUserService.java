package com.sunsheen.mom.system.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.IamAccountDto;
import com.sunsheen.mom.system.pojo.IamLoginDto;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 用户相关接口
 * @author ws
 */
public interface SystemUserService {
    /**
     * 登录
     * @param account
     * @param password
     * @return
     */
    Restful<IamLoginDto> login(String account, String password);
    /**
     * 登出
     * @param token
     * @return
     */
    Restful<?> logout(String token, String refreshToken);
    /**
     * 获取公钥
     * @return
     */
    Restful<?> getPublicKey();
    /**
     * 校验令牌
     * @param token
     * @param refreshToken
     * @return
     */
    Restful<IamLoginDto> checkToken(String token, String refreshToken);
    /**
     * 获取用户信息
     * @param token
     * @return
     */
    Restful<?> getUserInfo(String token);

    /**
     * 从Token获取用户信息
     * @return
     */
    Restful<IamAccountDto> findUserByToken(String token, String refreshToken);

}
