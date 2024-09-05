package com.sunsheen.mom.common.pojo.metadata.component;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.metadata.JsMethodMetadata;

import lombok.Data;

@Data
public class PageComponentsTreeMetadata {

    private String componentName;

    private String id;

    private Map<String, Object> props;

    private String fileName;

    private String css;

    private Boolean hidden;

    private Map<String, JsMethodMetadata> methods;

    private String conditionGroup;

    private String title;

    private Map<String, Object> lifeCycles;

    private Boolean condition;

    private Boolean isLocked;

    private Map<String, Object> state;

    private Map<String, Object> dataSource;

    private List<Object> children;

    private String projectName;
}
