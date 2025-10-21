package com.sunsheen.mom.design.event.observer;

import com.sunsheen.mom.design.event.UseCaseDiagramUpdateEvent;
import com.sunsheen.mom.design.pojo.entity.DataFlowDiagram;
import com.sunsheen.mom.design.repository.DataFlowDiagramRepository;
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

    @EventListener
    @Transactional
    public void handleDeleteFlowDiagramTotal(UseCaseDiagramUpdateEvent useCaseDiagramUpdateEvent){
        if (useCaseDiagramUpdateEvent.getSceneId()!=null){
            flowDiagramService.deleteFlowTotalDiagram(useCaseDiagramUpdateEvent.getSceneId());
        }
    }

    @EventListener
    @Transactional
    public void handleDeleteFlowDiagram(UseCaseDiagramUpdateEvent useCaseDiagramUpdateEvent){
        if (useCaseDiagramUpdateEvent.getUseCaseDiagramId()!=null){
            flowDiagramService.deleteFlowDiagram(useCaseDiagramUpdateEvent.getUseCaseDiagramId());
        }
    }

//    @EventListener
//    @Transactional
//    public void handleDeleteDFD1(UseCaseDiagramUpdateEvent useCaseDiagramUpdateEvent){
//        if (useCaseDiagramUpdateEvent.getSceneId()!=null){
//            DataFlowDiagram bySceneId = dataFlowDiagramRepository.findBySceneId(useCaseDiagramUpdateEvent.getSceneId());
//            if (bySceneId!=null){
//                bySceneId.setDfd1DrawioContent(null);
//                dataFlowDiagramRepository.save(bySceneId);
//            }
//
//        }
//    }
}
