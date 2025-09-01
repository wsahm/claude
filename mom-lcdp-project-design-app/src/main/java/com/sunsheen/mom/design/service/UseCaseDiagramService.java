package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramCreateDto;

import java.util.List;

public interface UseCaseDiagramService {
    String generateUseCaseDiagram(List<String> actorNames,
                                  List<String> mainUseCases,
                                  List<String>... subUseCases);

    String generateCandidateSystemUseCase(UseCaseDiagramCreateDto useCaseDiagramCreateDto);
}
