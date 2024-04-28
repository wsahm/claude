package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class RelEntity {
    private String relId;
    private String preId;
    private String afterId;
    private String compType;
    private String isUpdw;
    private String relStorePath;
    private String creationDate;
}
