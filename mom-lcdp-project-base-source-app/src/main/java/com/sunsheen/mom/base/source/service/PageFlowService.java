package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;

import java.util.List;

public interface PageFlowService {
    
    Restful findAll();

	Restful<List<Resource>> findAll(BaseLimitDto limitDto);
}
