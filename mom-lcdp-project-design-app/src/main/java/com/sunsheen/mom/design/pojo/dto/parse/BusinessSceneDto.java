package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class BusinessSceneDto {
    private DiagramDto activityDiagram;
    private String code;
    private String describe;
    private String otherBusinessObject;
    private List<RuleDto> rules;
    private String sceneName;
    private List<SceneUnitAreaDto> sceneUnitAreas;
    private DiagramDto stateDiagram;
    private String mainBusinessObject;
}
