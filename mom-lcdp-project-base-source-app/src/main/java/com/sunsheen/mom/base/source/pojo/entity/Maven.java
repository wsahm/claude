package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class Maven {

    private String id;

    private String original;

    private String groupId;

    private String artifactId;

    private String version;

    private Long createTime;

    private Long updateTime;
}
