package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.Restful;

public interface SceneUnitService {

    Restful findAll(ResourceLimitDto resourceLimitDto);

	Restful<?> findById(String id);

	Restful<?> editSceneUnit(String id, String name, String description);
}
