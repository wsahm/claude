package com.sunsheen.mom.generate.utils;

import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.generate.strategy.ResourceAuthOperateStrategy;

import java.util.Map;

public class BeanManager {
    /**
     * 根据资源类型获取对应的权限操作策略
     * @param code
     * @return
     */
    public static ResourceAuthOperateStrategy getResourceAuthOperateStrategy(String code) {
        Map<String, ResourceAuthOperateStrategy> beanMap = SpringContextUtil.getBeanMap(ResourceAuthOperateStrategy.class);
        for (ResourceAuthOperateStrategy strategy : beanMap.values()) {
            boolean flag = strategy.getType().stream().anyMatch(code::startsWith);
            if (flag) {
                return strategy;
            }
        }
        return null;
    }
}
