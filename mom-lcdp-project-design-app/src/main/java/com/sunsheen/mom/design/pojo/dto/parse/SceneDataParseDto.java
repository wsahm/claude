package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class SceneDataParseDto {
    private String rank;
    private String major;
    private String factory;
    private String version;
    private List<SceneParseDto> scene;
}
