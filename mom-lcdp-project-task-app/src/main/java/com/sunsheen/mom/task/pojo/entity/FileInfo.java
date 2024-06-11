package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class FileInfo {
    private String fileId;
    private String fileName;
    private String fileDesc;
    private String fileCode;
    private String fileType;
    private String fileAddr;
    private Double fileVersion;
    private String fileSize;
    private String uploadAccount;
    private String uploadTime;
    private String relateTableName;
    private String relateId;
    private String projectId;
    private String uploadName;
}
