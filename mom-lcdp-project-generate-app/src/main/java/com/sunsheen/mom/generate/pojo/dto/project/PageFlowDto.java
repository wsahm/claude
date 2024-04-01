package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.metadata.JsMethodMetadata;
import lombok.Data;

import java.util.Map;

@Data
public class PageFlowDto {

    private String original;

    private String methodName;

    private Map<String, Object> graphData;

    private Map<String, Object> globalData;

    private Map<String, Object> flowArgumentsData;

    private Map<String, Object> nodesDescription;

    private Map<String, Object> returnJSON;

    private Map<String, Object> judgeIndex;

    private JsMethodMetadata jsMethod;
}
