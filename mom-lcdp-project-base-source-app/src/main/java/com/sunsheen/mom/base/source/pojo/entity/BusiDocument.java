package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.util.List;

@Data
public class BusiDocument {
    private String docuId;
    private String objId;
    private String docuCode;
    private String docuName;
    private String docuDesc;
    private String docuStorePath;
    private String version;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
    private List<BusiDocumentItem> items;
}
