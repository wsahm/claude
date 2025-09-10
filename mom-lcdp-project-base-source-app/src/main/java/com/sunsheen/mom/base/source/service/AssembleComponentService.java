package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.common.pojo.Restful;

public interface AssembleComponentService {
    /**
     * 获取全部服务组件
     * @return
     */
    Restful<?> findAll();

    /**
     * 获取服务组件
     * @param limitDto
     * @return
     */
    Restful<?> find(ComponentLimitDto limitDto);

    /**
     * 获取服务组件详情
     * @param id
     * @return
     */
    Restful<?> findById(String id);

    /**
     * 编辑服务组件
     * @param id
     * @param name
     * @param description
     * @return
     */
    Restful<?> edit(String id, String name, String description);

    /**
     * 获取服务组件树
     * @return
     */
    Restful<?> tree(TreeQueryParams params);
}
