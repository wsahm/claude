package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;
import com.sunsheen.mom.generate.service.CopyResourceService;
import com.sunsheen.mom.generate.strategy.CopyResourceStrategy;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

/**
 * @author ws
 */
@Service
public class CopyResourceServiceImpl implements CopyResourceService {
    @Resource
    private ApplicationContext applicationContext;
    @Override
    public Restful<?> copy(CopyResourceDto copyResourceDto, Class<? extends CopyResourceStrategy> type) {
        CopyResourceStrategy strategy = applicationContext.getBean(type);
        strategy.copy(copyResourceDto);
        return Restful.ok("复制成功");
    }
}
