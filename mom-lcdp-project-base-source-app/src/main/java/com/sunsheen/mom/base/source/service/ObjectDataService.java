package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ObjectDataLimitDto;
import com.sunsheen.mom.common.pojo.Restful;

public interface ObjectDataService {
    
    Restful find(ObjectDataLimitDto objectDataLimitDto);
}
