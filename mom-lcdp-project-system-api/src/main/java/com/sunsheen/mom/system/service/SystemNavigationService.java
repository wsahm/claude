package com.sunsheen.mom.system.service;

import com.sunsheen.mom.common.pojo.Restful;

import java.net.URI;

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
    /**
     * 复制导航数据。会级联复制“类型、权限、角色权限”三种数据。
     *
     * @param fromType 类型code
     * @param toType   目标code，应用标识。
     * @param toName   目标名，应用名名。
     * @return
     */
    Restful<?> copyNavigation(String fromType, String toType, String toName);
}
