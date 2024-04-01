package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.metadata.ComponentsTreeMetadata;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PageDto {

    private String original;

    private String version;

    private List<Map<String, Object>> componentsMap;

    private List<ComponentsTreeMetadata> componentsTree;

    private Map<String, Object> i18n;

}
