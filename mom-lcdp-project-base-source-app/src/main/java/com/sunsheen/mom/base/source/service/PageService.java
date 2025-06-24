package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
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
}
