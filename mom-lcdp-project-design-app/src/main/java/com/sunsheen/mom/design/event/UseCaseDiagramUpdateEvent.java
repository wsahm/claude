package com.sunsheen.mom.design.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class UseCaseDiagramUpdateEvent extends ApplicationEvent {
    private String sceneId;
    private String useCaseDiagramId;
    public UseCaseDiagramUpdateEvent(Object source,String sceneId,String useCaseDiagramId) {
        super(source);
        this.sceneId =sceneId;
        this.useCaseDiagramId = useCaseDiagramId;
    }

    public UseCaseDiagramUpdateEvent(Object source,String sceneId) {
        super(source);
        this.sceneId =sceneId;
    }
}
