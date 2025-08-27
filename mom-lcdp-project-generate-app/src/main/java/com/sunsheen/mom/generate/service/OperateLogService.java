package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.generate.pojo.dto.log.OperateLogLimitDto;
import com.sunsheen.mom.generate.pojo.entity.LogEntity;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OperateLogService {
    /**
     * 保存
     * @param log
     */
    void save(LogEntity log);

    /**
     * 获取用户操作日志
     * @param params
     * @return
     */
    Page<LogEntity> list(OperateLogLimitDto params);
}
