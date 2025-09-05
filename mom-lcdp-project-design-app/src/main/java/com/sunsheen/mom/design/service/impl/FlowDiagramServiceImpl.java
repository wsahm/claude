package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.FlowDiagram;
import com.sunsheen.mom.design.repository.FlowDiagramRepository;
import com.sunsheen.mom.design.service.FlowDiagramService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class FlowDiagramServiceImpl implements FlowDiagramService {
    @Resource
    FlowDiagramRepository flowDiagramRepository;

    @Override
    public Restful getGeneralFlowDiagram(String useCaseDiagramId) {
        FlowDiagram flowDiagram = flowDiagramRepository.findByUseCaseDiagramId(useCaseDiagramId);
        // 如果没有图数据，生成图并返回
        if (flowDiagram == null){

        }
        return null;
    }
}
