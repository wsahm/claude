package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.DataFlowDiagramSaveDto;

public interface DataFlowDiagramService {
    Restful getDataFlowDiagram(String sceneId);

    Restful save(DataFlowDiagramSaveDto dataFlowDiagramSaveDto);

    Restful getObjects(String sceneId);
}
