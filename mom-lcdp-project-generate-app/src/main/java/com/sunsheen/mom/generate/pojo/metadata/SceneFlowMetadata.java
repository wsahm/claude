package com.sunsheen.mom.generate.pojo.metadata;

import lombok.Data;

import java.util.Map;

@Data
public class SceneFlowMetadata {

    private Map<String, Node> nodes;

    private Map<String, Line> lines;

    @Data
    public static class Node {
        private String key;
        private String name;
        private Integer left;
        private Integer top;
        private String type;
        private Integer width;
        private Integer height;
        private Boolean alt;
        private String messageType;
        private String nodeType;
        private String openId;
        private String original;
        private Parameter parameter;
    }

    @Data
    public static class Parameter {
        private String id;
        private String code;
        private String type;
        private String version;
    }

    @Data
    public static class Line {
        private String type;
        private String from;
        private String to;
        private String name;
        private String lp;
        private String mode;
    }
}
