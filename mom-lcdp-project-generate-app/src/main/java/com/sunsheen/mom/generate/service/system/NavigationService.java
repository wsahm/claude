package com.sunsheen.mom.generate.service.system;

import com.sunsheen.mom.common.pojo.Restful;
import jakarta.servlet.http.HttpServletRequest;

public interface NavigationService {
    /**
     * 获取当前用户菜单
     * @param type
     * @return
     */
    Restful<?> list(String type);
}
