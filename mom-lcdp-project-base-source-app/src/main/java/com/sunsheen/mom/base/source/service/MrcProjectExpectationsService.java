package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.vo.HistoricalBindVo;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;

import java.util.List;

public interface MrcProjectExpectationsService {

	Restful findAll(ResourceLimitDto resourceLimitDto);

    Restful findAllControlView(ResourceLimitDto resourceLimitDto);

    Restful findAllMrcRole(ResourceLimitDto resourceLimitDto);

    Restful findAllBusinessGather(ResourceLimitDto resourceLimitDto);

    Restful findDocGather(ResourceLimitDto resourceLimitDto);

    Restful findControlIndex(ResourceLimitDto resourceLimitDto);

    Restful findAllControlViewUnit(ResourceLimitDto resourceLimitDto);

    Restful HistoricalClassification();

    Restful HistoricalBind(HistoricalBindVo historicalBindVo);

    Restful secondaryTreeInterface();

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
