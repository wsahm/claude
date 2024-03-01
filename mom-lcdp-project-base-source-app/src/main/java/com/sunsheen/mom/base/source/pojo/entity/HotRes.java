package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class HotRes {
    private String id;
    private String resName;
    private String resType;
    private String createdBy;
    private Integer downCnt;
    private Integer rowNum;
}
