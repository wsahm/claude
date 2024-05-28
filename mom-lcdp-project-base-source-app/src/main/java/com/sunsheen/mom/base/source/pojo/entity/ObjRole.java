package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.time.Instant;

@Data
public class ObjRole {
    private String id;
    private String name;
    private String storPath;
    private String isPub;
    //关联的角色权限
    private Integer permCnt;
    private Integer downCnt;
    private String code;
    private String desc;
    private Double version;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
    protected Instant createdAt;
    protected Instant updatedAt;
}
