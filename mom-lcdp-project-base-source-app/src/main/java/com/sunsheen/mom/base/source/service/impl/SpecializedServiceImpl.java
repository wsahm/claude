package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.mom.base.source.pojo.vo.SceneDetailsVo;
import com.sunsheen.mom.base.source.service.SpecializedService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * ClassName: SpecializedServiceImpl
 * Package: com.sunsheen.mom.base.source.service.impl
 * Description:
 *
 * @Author 杨晗宇
 * @Create 2025/7/15 14:46
 * @Version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpecializedServiceImpl implements SpecializedService {
    @Override
    public Restful findAll(ResourceLimitDto resourceLimitDto) {
        return null;
    }

    @Override
    public Restful<SceneDetailsVo> findById(String id) {
        return null;
    }
}
