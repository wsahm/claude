package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.generate.pojo.entity.LogEntity;

public interface OperateLogService {
    /**
     * 保存
     * @param log
     */
    void save(LogEntity log);
}
