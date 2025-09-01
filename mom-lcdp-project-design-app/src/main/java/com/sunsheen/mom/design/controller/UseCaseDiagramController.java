package com.sunsheen.mom.design.controller;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.UseCaseDiagramCreateDto;
import com.sunsheen.mom.design.service.UseCaseDiagramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用例图管理")
@RestController
@RequestMapping("/usecase-diagram")
@CrossOrigin(allowedHeaders = "*", origins = "*", methods = {})
public class UseCaseDiagramController {
    @Resource
    UseCaseDiagramService useCaseDiagramService;

    @Operation(summary = "获取用例图")
    @GetMapping("/generate")
    public Restful generateUseCaseDiagram(@RequestBody UseCaseDiagramCreateDto useCaseDiagramCreateDto){
        String useCaseDiagram = useCaseDiagramService.generateCandidateSystemUseCase(useCaseDiagramCreateDto);
        return Restful.builder().data(useCaseDiagram).build();
    }
}
