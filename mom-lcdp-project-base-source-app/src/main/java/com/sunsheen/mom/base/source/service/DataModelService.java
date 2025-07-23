package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;

/**
 * @author ws
 */
public interface DataModelService {
    /**
     * 查询所有数据模型
     * @return
     */
    Restful list();

    /**
     * 分页查询数据模型
     * @param limitDto
     * @return
     */
    Restful<?> findPage(ComponentLimitDto limitDto);

    /**
     * 查询数据模型树
     * @return
     */
    Restful<?> tree();

    /**
     * 编辑数据模型
     * @param vo
     * @return
     */
    Restful<?> editDataModel(ResourceVo vo);

    /**
     * 根据id查询
     * @param id
     * @return
     */
    Restful<?> findById(String id);
}
