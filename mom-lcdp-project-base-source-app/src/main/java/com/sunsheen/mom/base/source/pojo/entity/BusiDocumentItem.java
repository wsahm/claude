package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class BusiDocumentItem {
    private String itemId;
    private String docuId;
    private String itemCode;
    private String itemName;
    private String itemDesc;
    private String isRequ;
    private String itemType;
    private Integer itemLeng;
    private Integer itemDeci;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
}
