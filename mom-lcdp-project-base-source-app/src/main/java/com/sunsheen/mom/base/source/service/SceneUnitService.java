package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.download.FileTaskDto;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.Restful;

public interface SceneUnitService {

    Restful findAll(ResourceLimitDto resourceLimitDto);

	Restful<SceneUnitDetailsVo> findById(String id);

	Restful<?> editSceneUnit(String id, String name, String description);

	Restful<FileTaskDto> zipHpk(String id);
}
