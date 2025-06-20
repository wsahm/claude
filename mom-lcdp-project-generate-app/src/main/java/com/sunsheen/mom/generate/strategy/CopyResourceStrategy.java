package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.CopyResourceDto;

/**
 * 复制资源策略
 * @author ws
 */
public interface CopyResourceStrategy {
    /**
     * 复制资源
     * @param copyResourceDto
     */
    Restful<?> copy(CopyResourceDto copyResourceDto);
}
