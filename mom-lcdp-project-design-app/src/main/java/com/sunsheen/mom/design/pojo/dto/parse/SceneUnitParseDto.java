package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class SceneUnitParseDto {
    private String sceneUnit;
    private String sceneUnitNumber;
    private String userRole;
    private String description;
    private String domain;
    private String category;
    private List<String> predecessorSceneUnit;
    private List<String> successorSceneUnit;
    private String upstreamScene;
    private String relatedBusinessScenes;
    private String startState;
    private String endState;
    private String relatedBusinessObjects;
    private List<InputOutputParseDto> inputOutput;
    private String externalInterfaces;
    private SystemEquipmentParseDto systemEquipment;
    private List<BusinessUseCaseParseDto> businessUseCases;
}
