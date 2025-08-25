package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.generate.pojo.entity.LogEntity;
import com.sunsheen.mom.generate.repository.OperateLogRepository;
import com.sunsheen.mom.generate.service.OperateLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class OperateLogServiceImpl implements OperateLogService {
    @Resource
    private OperateLogRepository logRepository;
    @Override
    public void save(LogEntity log) {
        logRepository.save(log);
    }
}
