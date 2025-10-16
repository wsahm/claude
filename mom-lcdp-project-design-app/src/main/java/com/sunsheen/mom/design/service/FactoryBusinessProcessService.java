package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface FactoryBusinessProcessService {
    Restful getAllFactoryBusinessProcessData();

    Restful getFactoryBusinessProcessData(String businessProcessId);

    Restful getFactoryBusinessDataFlowData(String businessProcessId);
}
