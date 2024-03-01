package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.util.List;

@Data
public class DataModelTable {
    private String tabId;
    private String tabCode;
    private String tabName;
    private String srcId;
    private String version;
    private String tabStorePath;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
    private List<DataModelTableDetail> items;
}
