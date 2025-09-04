package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.vo.PageResourceVo;

/**
 * 页面接口
 * @author ws
 */
public interface PageService {
    /**
     * 查询所有页面
     * @return
     */
    Restful findAll();
    /**
     * 条件查询页面
     * @param resourceLimitDto
     * @return
     */
    Restful findAll(ResourceLimitDto resourceLimitDto);
    /**
     * 根据id查询页面
     * @param id
     * @return
     */
    Restful<PageResourceVo> findById(String id);

    /**
     *
     * 查询页面树
     * @return
     */
    Restful<ComponentTreeVo> tree(TreeQueryParams params);

    /**
     * 编辑页面
     * @param id
     * @param name
     * @param description
     * @return
     */
    Restful<?> edit(String id, String name, String description);
}
