package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.Restful;

public interface SceneService {

	Restful findAll(ResourceLimitDto resourceLimitDto);

	Restful<SceneDetailsVo> findById(String id);

	Restful<?> editScene(String id, String name, String description);

	Restful<?> findByTree(ResourceLimitDto resourceLimitDto);

	/**
	 * 场景分类树
	 * @return
	 */
	Restful<?> tree(TreeQueryParams params);

}
