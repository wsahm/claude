package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ResourceKeywordDto;
import com.sunsheen.mom.base.source.pojo.entity.ResourceKeyword;
import com.sunsheen.mom.base.source.pojo.vo.RecommendVo;

import java.util.List;

public interface RecommendService {

    /**
     * 根据构件类型推荐构件
     * @param type
     * @return
     */
    List<RecommendVo> find(String type, String inputKeyword);

    /**
     * 新增或修改构件关键字
     * @param resourceKeyword
     */
    void save(ResourceKeywordDto resourceKeyword);

    /**
     * 根据构件id删除构件关键字
     * @param resourceId
     */
    void deleteByResourceId(String resourceId);

    /**
     * 根据构件ids删除构件关键字
     * @param resourceIds
     */
    void deleteByResourceIds(List<String> resourceIds);

    /**
     * 新增构件关键字
     * @param description
     * @param resourceId
     */
    void saveKeyword(String description, String resourceId);
}
