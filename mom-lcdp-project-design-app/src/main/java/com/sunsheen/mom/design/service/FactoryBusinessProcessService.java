package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.ProcessDiagramSavaDto;

public interface FactoryBusinessProcessService {
    Restful getAllFactoryBusinessProcessData();

    Restful getFactoryBusinessProcessData(String businessProcessId);

    Restful getFactoryBusinessDataFlowData(String businessProcessId);

    Restful save(ProcessDiagramSavaDto processDiagramSavaDto);
}
