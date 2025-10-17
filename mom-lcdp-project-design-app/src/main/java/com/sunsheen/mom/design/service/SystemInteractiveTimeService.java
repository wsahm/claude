package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramSaveDto;
import com.sunsheen.mom.design.pojo.dto.FlowDiagramTotalSaveDto;
import com.sunsheen.mom.design.pojo.dto.SystemInteractiveTimeDiagramSaveDto;

import java.util.List;

public interface SystemInteractiveTimeService {
    Restful getModuleRelateObjects(String sceneId, String moduleName);

    Restful getSITDiagram(String useCaseDiagramId, List<String> objects);

    Restful saveSITDiagram(SystemInteractiveTimeDiagramSaveDto sitDiagramSaveDto);

    Restful getObjectsOfSitd(String useCaseDiagramId);

    Restful getConfirmSystemUseCaseData(String useCaseDiagramId);

    Restful deleteSitDiagram(String useCaseDiagramId);

    Restful getSystemInteractiveInfomation(String useCaseItemId);

    public List<String> getAllSITDiagramIds();

}
