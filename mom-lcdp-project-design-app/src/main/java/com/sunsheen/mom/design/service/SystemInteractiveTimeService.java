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

    List<String> getAllSITDiagramIds();

    Restful getEnterpriseUseCaseInfo(String useCaseItemId);
    Restful getEnterpriseInteractiveTimeDiagram(String confirmSystemUseCaseId, List<String> objects);
    Restful getEnterpriseRelateObjects(String useCaseItemId);
}
