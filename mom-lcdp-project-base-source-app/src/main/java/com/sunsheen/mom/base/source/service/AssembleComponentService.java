package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface AssembleComponentService {
    /**
     * 获取全部服务组件
     * @return
     */
    Restful<?> findAll();
}
