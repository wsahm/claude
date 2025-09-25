package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class SceneUnitAreaDto {
    private String name;
    private List<SceneUnitDto> sceneUnits;
}
