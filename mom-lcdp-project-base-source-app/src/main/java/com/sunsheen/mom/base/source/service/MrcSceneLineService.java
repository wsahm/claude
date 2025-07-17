package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;

/**
 * ClassName: MrcSceneLineService
 * Package: com.sunsheen.mom.base.source.service
 * Description:
 *
 * @Author 杨晗宇
 * @Create 2025/7/17 16:55
 * @Version 1.0
 */
public interface MrcSceneLineService {
    Restful findAll(ResourceLimitDto resourceLimitDto);
}
