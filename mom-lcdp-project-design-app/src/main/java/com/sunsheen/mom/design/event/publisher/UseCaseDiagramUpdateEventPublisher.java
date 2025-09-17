package com.sunsheen.mom.design.event.publisher;

import com.sunsheen.mom.design.event.UseCaseDiagramUpdateEvent;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class UseCaseDiagramUpdateEventPublisher {
    @Resource
    ApplicationEventPublisher eventPublisher;
    public void onUseCaseDiagramUpdate(String sceneId,String useCaseDiagramId){
        eventPublisher.publishEvent(new UseCaseDiagramUpdateEvent(this,sceneId,useCaseDiagramId));
    }
}
