package com.sunsheen.mom.common.pojo.dto;

import lombok.Data;

@Data
public class MavenDto {

    private String id;

    private String original;

    private String groupId;

    private String artifactId;

    private String description;

    private String version;

    private Long createTime;

    private Long updateTime;
}
