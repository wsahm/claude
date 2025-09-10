package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface FlowDiagramService {
    Restful getGeneralFlowTotalDiagram(String sceneId);

    Restful deleteFlowTotalDiagram(String sceneId);

    Restful getFlowDiagram(String useCaseDiagramId);
}
