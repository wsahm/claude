package com.sunsheen.mom.generate.pojo.dto.pm;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DefinitionDto {

    private String uniquekey;
    private String name;
    private Integer version;
    private String id;
    private String content;
    private Integer state;
    private String type;
    private Map<String, Object> params;
    private String code;

    @Data
    public static class DefinitionContentDto {

        private String uniquekey;
        private String name;
        private Integer initNum;
        private Map<String, nodeDto> nodes;
        private Map<String, lineDto> lines;
        private Map<String, Object> areas;
        private ConfigDto config;
    }

    @Data
    private static class nodeDto {
        private String key;
        private String name;
        private Integer left;
        private Integer top;
        private String type;
        private String width;
        private String height;
        private Boolean alt;
    }

    @Data
    private static class lineDto {
        private String type;
        private String from;
        private String to;
        private String name;
        private String lp;
        private String mode;
        private Boolean alt;

    }

    @Data
    private static class ConfigDto {
        private Integer completeStatus;
        private Integer completeCallback;
        private List<Object> selectedNodes;
    }
}


