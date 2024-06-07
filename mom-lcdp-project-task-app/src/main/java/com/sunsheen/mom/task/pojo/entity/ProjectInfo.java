package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class ProjectInfo {
    private String projectId;
    private String projectName;
    private String projectCode;
    private String projectDesc;
    private String projectImg;
    private Integer projectState;
    private Double projectProgress;
    private Integer isPublic;
    private Integer isArchived;
    private String planStarttime;
    private String planEndtime;
    private String createAccount;
    private String createTime;
    private String createName;
}
