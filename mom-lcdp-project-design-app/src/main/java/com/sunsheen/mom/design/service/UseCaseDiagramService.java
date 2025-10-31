package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.SystemUseCaseConfirmAddDto;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramCreateDto;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramSavaDto;
import com.sunsheen.mom.design.pojo.entity.SystemConfirmUseCaseEnterprise;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagramEnterprise;

import java.util.List;

public interface UseCaseDiagramService {
    Restful generateCandidateSystemUseCase(UseCaseDiagramCreateDto useCaseDiagramCreateDto);

    Restful getList(String sceneId);

    Restful getContent(String useCaseDiagramId);

    Restful saveUseCaseDiagram(UseCaseDiagramSavaDto useCaseDiagramSavaDto);

    Restful getBusinessUseCaseInfo(String id);

    Restful addUseCaseDiagram(String sceneId, String name);

    Restful addSystemUseCaseConfirm(List<SystemUseCaseConfirmAddDto> systemUseCaseConfirm);

    Restful deleteUseCaseDiagram(String useCaseDiagramId);

    List<UseCaseDiagram> getCompleteList(String sceneId);

    Restful getSystemUseCaseConfirm(String itemId);

    Restful getSystemUseCaseinfo(String systemUseCaseId);

    Restful getUseCaseDiagramEnterprise(String operationControlViewId);

    Restful saveUseCaseDiagramEnterprise(UseCaseDiagramEnterprise useCaseDiagramEnterprise);

    Restful getBusinessUseCaseEnterpriseInfo(String itemId);

    Restful getSystemUseCaseConfirmEnterpriseInfo(String itemId);

    Restful addSystemUseCaseConfirmEnterprise(List<SystemConfirmUseCaseEnterprise> systemUseCaseConfirm);

    Restful renameUseCaseDiagram(String useCaseDiagramId, String newName);
}
