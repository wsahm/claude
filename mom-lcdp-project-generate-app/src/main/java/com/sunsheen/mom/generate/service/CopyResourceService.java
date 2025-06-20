package com.sunsheen.mom.generate.service;


import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;
import com.sunsheen.mom.generate.strategy.CopyResourceStrategy;

/**
 * 复制资源服务
 * @author ws
 */
public interface CopyResourceService {
    /**
     * 复制资源
     * @param copyResourceDto
     * @return
     */
    Restful<?> copy(CopyResourceDto copyResourceDto, Class<? extends CopyResourceStrategy> type);
}
