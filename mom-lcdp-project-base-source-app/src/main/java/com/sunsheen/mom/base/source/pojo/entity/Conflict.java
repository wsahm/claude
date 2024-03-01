package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;


@Data
public class Conflict {

    private String id;
    private String resType;
    private String resTypeName;
    private String resId;
    private String resFilepath;
    private String resFilename;
    private String resContent;
    private String resIml;
    private String confType;
    private String confCause;
    private String confVersion;
    private String confVersionDesc;
    private String handleType;
    private String orgFilepath;
    private String npmCodeAddr;
    private double orgSize;
    private String orgCtime;
    private double nowSize;
    private String nowCtime;
    private String templibId;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String isDeal;
}
