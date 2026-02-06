package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.common.pojo.Restful;

import java.util.List;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
public interface BusinessComponentService {
	Restful<ComponentTreeVo> tree(TreeQueryParams params);

	Restful<List<Resource>> findAll(ComponentLimitDto limitDto);

	Restful<?> find(String id);

	Restful<?> update(ResourceVo resource);

	/**
	 * 查找所有业务构件
	 * @return
	 */
	Restful<?> findAll();

}
