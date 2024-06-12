package com.sunsheen.mom.common.pojo.dto;

import lombok.Data;

@Data
public class MavenDto {

    /**
     * 来源
     */
    private String original;

    private String groupId;

    private String artifactId;

    private String version;

    private String description;
}
