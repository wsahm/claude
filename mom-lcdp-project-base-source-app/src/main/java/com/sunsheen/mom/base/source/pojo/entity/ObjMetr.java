package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class ObjMetr {
    private String id;
    private String name;
    private String storPath;
    private String isPub;
    private Integer downCnt;
    private Integer docuCnt;
    private String code;
    private String desc;
    private String prod;
    private String prodPhon;
    private String prov;
    private String provPhon;
    private Double version;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
}
