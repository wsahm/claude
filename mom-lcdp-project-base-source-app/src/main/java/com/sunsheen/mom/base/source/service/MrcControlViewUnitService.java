package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;

public interface MrcControlViewUnitService {

	Restful findAll(ResourceLimitDto resourceLimitDto);

//	Restful<SceneUnitDetailsVo> findById(String id);
//
//	Restful<?> editSceneUnit(String id, String name, String description);
//
//	Restful<List<SceneMetadata>> findAllDetails();
//
//	Restful<?> findByTree(ResourceLimitDto resourceLimitDto);
//
//	/**
//	 * 查询所有场景单元
//	 * @return
//	 */
//	Restful findAll();

}
