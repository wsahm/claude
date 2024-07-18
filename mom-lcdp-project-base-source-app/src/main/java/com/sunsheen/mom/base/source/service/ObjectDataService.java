package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.Restful;

public interface ObjectDataService {

    Restful find(ResourceLimitDto resourceLimitDto);
}
