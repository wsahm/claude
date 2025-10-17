package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

@Data
public class BaseSourceDto {
    private String id;
    private String code;
    private String name;
    private String description;
    private String bucket;
    private String version;

    private BaseSourceTypeDto resourceType;

    @Data
    public static class BaseSourceTypeDto {
        private String id;
        private String code;
        private String name;
        private BaseSourceTypeDto parent;
    }
}
