package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class SceneParseDto {
    private String sceneName;
    private String sceneNumber;
    private String description;
    private String mainObject;
    private String otherObjects;
    private String businessRules;
    private List<SceneUnitParseDto> sceneUnits;
}
