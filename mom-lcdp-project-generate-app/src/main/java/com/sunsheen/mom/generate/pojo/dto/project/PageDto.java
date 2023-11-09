package com.sunsheen.mom.generate.pojo.dto.project;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PageDto {

    private String version;

    private List<Map<String, Object>> componentsMap;

    private List<Map<String, Object>> componentsTree;

    private Map<String, Object> i18n;
}
