package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;

public interface FunctionalModuleService {

    Restful getFunctionalModuleDiagram(String sceneId);

    Restful saveFunctionalModuleDiagram();

}
