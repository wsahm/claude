package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.vo.ResourceInfoVo;
import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.Restful;

public interface SceneService {

    Restful findAll(ResourceLimitDto resourceLimitDto);

	Restful<?> findById(String id);

	Restful<?> editScene(String id, String name, String description);
}
