package com.sunsheen.mom.tj.client.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * 宁夏应急系统系统相关接口
 * @author ws
 */
public interface TjSystemService {
    /**
     * 登录
     * @return
     */
    Restful<?> login();

    /**
     * 登出
     * @return
     */
    Restful<?> logout();

    /**
     * 校验权限
     * @return
     */
    Restful<Boolean> checkAuth();

    /**
     * 获取访问sessionId
     */
    Restful<String> getSessionId();
}
