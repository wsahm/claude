package com.sunsheen.mom.system.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * 导航栏相关接口
 * @author ws
 */
public interface SystemNavigationService {
    /**
     * 获取当前用户的导航栏数据
     * @param type
     * @param token
     * @return
     */
    Restful<?> list(String type, String token);
}
