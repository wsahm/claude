package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;

/**
 * ClassName: FactoryService
 * Package: com.sunsheen.mom.base.source.service
 * Description:
 *
 */
public interface FactoryService {
    Restful findAll(ResourceLimitDto resourceLimitDto);
}
