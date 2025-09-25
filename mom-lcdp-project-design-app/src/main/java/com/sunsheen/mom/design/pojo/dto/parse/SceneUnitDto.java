package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class SceneUnitDto {
    private String name;
    private String area;
    private String code;
    private String description;
    private String frontSceneUnit;
    private String afterSceneUnit;
    private String startState;
    private String endState;
    private String role;
    private String upScene;
    private String relateScene;
    private List<InterfaceDto> interfaces;
    private List<ObjectRefDto> obiects;
    private DiagramDto usecaseDiagram;
}
