package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;

/**
 * ClassName: MrcSceneUnitsService
 * Package: com.sunsheen.mom.base.source.service
 * Description:
 *
 */
public interface MrcSceneUnitsService {
    Restful findAll(ResourceLimitDto resourceLimitDto);
}
