package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.DataFlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.entity.DataFlowDiagramFactory;

public interface DataFlowDiagramService {
    Restful getDataFlowDiagram(String sceneId);

    Restful save(DataFlowDiagramSaveDto dataFlowDiagramSaveDto);

    Restful getObjects(String sceneId);

    Restful getDataFlowDiagramFactory(String bpdId);

    Restful saveDataFlowDiagramFactory(DataFlowDiagramFactory dataFlowDiagramFactory);

    Restful reset(String sceneId);

    Restful getProcessLibrary(String sceneId);

    Restful getActors(String sceneId);
}
