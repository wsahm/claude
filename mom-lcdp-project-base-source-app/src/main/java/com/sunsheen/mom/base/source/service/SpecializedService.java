package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;

/**
 * ClassName: SpecializedService
 * Package: com.sunsheen.mom.base.source.service
 * Description:
 *
 * @Author 杨晗宇
 * @Create 2025/7/15 14:43
 * @Version 1.0
 */
public interface SpecializedService {
    Restful findAll(ResourceLimitDto resourceLimitDto);

    Restful<SceneDetailsVo> findById(String id);
}
