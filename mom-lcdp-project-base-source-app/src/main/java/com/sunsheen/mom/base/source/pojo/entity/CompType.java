package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class CompType {
    private String compTypeId;
    private String compTypeName;
    private String compTypeCode;
    private String compGridName;
    private String parentId;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;

}
