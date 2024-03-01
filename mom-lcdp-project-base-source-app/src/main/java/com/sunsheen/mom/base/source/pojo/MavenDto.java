package com.sunsheen.mom.base.source.pojo;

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
}
