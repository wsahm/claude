package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;

/**
 * ClassName: FactoryRegionService
 * Package: com.sunsheen.mom.base.source.service
 * Description:
 *
 * @Author 杨晗宇
 * @Create 2025/7/16 15:23
 * @Version 1.0
 */
public interface FactoryRegionService {
    Restful findAll(ResourceLimitDto resourceLimitDto);
}
