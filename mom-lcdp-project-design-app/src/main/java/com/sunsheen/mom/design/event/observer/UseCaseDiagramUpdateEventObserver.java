package com.sunsheen.mom.design.event.observer;

import com.sunsheen.mom.design.event.UseCaseDiagramUpdateEvent;
import com.sunsheen.mom.design.pojo.entity.DataFlowDiagram;
import com.sunsheen.mom.design.pojo.entity.FlowDiagramTotal;
import com.sunsheen.mom.design.repository.DataFlowDiagramRepository;
import com.sunsheen.mom.design.repository.FlowDiagramRepository;
import com.sunsheen.mom.design.repository.FlowDiagramTotalRepository;
import com.sunsheen.mom.design.service.FlowDiagramService;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class UseCaseDiagramUpdateEventObserver {
    @Resource
    FlowDiagramService flowDiagramService;
    @Resource
    private DataFlowDiagramRepository dataFlowDiagramRepository;
    @Autowired
    private FlowDiagramRepository flowDiagramRepository;
    @Autowired
    private FlowDiagramTotalRepository flowDiagramTotalRepository;

    @EventListener
    @Transactional
    public void handleDeleteFlowDiagramTotal(UseCaseDiagramUpdateEvent useCaseDiagramUpdateEvent){
        if (useCaseDiagramUpdateEvent.getSceneId()!=null){
            FlowDiagramTotal flowDiagramTotal = flowDiagramTotalRepository.findBySceneId(useCaseDiagramUpdateEvent.getSceneId());
            if (flowDiagramTotal != null) {
                flowDiagramTotal.setIsNeedUpdate(1);
                flowDiagramTotalRepository.save(flowDiagramTotal);
            }
        }
    }

    @EventListener
    @Transactional
    public void handleDeleteFlowDiagram(UseCaseDiagramUpdateEvent useCaseDiagramUpdateEvent){
        if (useCaseDiagramUpdateEvent.getUseCaseDiagramId()!=null){
            flowDiagramService.deleteFlowDiagram(useCaseDiagramUpdateEvent.getUseCaseDiagramId());
        }
    }

}