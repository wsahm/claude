package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class DataModelFile {
    private String fileId;
    private String fileCode;
    private String fileName;
    private String srcId;
    private String fileAddr;
    private String version;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
}
