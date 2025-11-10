package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.OperationControlIndicator;

import java.util.List;

public interface OperationControlService {
    List<OperationControlIndicator> getIndicatorsInfo(String projectId);

    Restful getViewInterfaceFeatureList(String operationControlViewId);
}
