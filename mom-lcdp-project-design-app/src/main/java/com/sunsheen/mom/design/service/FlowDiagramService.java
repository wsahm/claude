package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramTotalSaveDto;

public interface FlowDiagramService {
    Restful getGeneralFlowTotalDiagram(String sceneId);

    Restful deleteFlowTotalDiagram(String sceneId);

    Restful getFlowDiagram(String useCaseDiagramId);

    Restful getSystemUseCase(String itemId);

    Restful saveFlowDiagram(FlowDiagramSaveDto flowDiagramSaveDto);

    Restful saveFlowDiagramTotal(FlowDiagramTotalSaveDto flowDiagramTotalSaveDto);

    Restful deleteFlowDiagram(String usecaseDiagramId);

    Restful resetFlowTotalDiagram(String sceneId);
}
