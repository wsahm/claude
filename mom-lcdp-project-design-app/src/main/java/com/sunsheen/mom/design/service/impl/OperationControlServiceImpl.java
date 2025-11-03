package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.OperationControlIndicator;
import com.sunsheen.mom.design.repository.OperationControlIndicatorRespository;
import com.sunsheen.mom.design.service.OperationControlService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationControlServiceImpl implements OperationControlService {
    @Resource
    OperationControlIndicatorRespository operationControlIndicatorRespository;

    @Override
    public List<OperationControlIndicator> getIndicatorsInfo(String projectId) {
        List<OperationControlIndicator> byProjectId = operationControlIndicatorRespository.findByProjectId(projectId);
        return byProjectId;
    }
}
