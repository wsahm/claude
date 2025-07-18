package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;

/**
 * ClassName: MrcSceneNodeService
 * Package: com.sunsheen.mom.base.source.service
 * Description:
 *
 */
public interface MrcSceneNodeService {
    Restful findAll(ResourceLimitDto resourceLimitDto);
}
