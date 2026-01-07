package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.vo.IndustryTreeVo;

import java.util.List;

/**
 * 行业
 */
public interface IndustryService {
    /**
     * 根据父级id查询行业
     * @param parentId
     * @return
     */
    List<Industry> getByParentId(String parentId);

    /**
     * 行业树
     * @return
     */
    List<IndustryTreeVo> tree();

    List<IndustryTreeVo> treeByType(String type);

    List<Industry> getAll();
}
