package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramCreateDto;

public interface UseCaseDiagramService {
    Restful generateCandidateSystemUseCase(UseCaseDiagramCreateDto useCaseDiagramCreateDto);

    Restful getList(Long sceneId);

    Restful getContent(Long useCaseDiagramId);
}
