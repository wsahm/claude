package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.SystemUseCaseConfirmAddDto;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramCreateDto;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;

import java.util.List;

public interface UseCaseDiagramService {
    Restful generateCandidateSystemUseCase(UseCaseDiagramCreateDto useCaseDiagramCreateDto);

    Restful getList(String sceneId);

    Restful getContent(String useCaseDiagramId);

    Restful saveUseCaseDiagram(String useCaseDiagramId, String content);

    Restful getBusinessUseCaseInfo(String id);

    Restful addUseCaseDiagram(String sceneId, String name);

    Restful addSystemUseCaseConfirm(SystemUseCaseConfirmAddDto systemUseCaseConfirm);

    Restful deleteUseCaseDiagram(String useCaseDiagramId);

    List<UseCaseDiagram> getCompleteList(String sceneId);
}
