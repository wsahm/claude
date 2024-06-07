package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class StoryInfo {
    private String storyId;
    private String storyName;
    private String storyCode;
    private String storyDesc;
    private String storyType;
    private Integer storyLevel;
    private Integer storyPoint;
    private Integer storyState;
    private Double storyProgress;
    private String epicId;
    private String chargeAccount;
    private String startTime;
    private String endTime;
    private String projectId;
    private String createAccount;
    private String createTime;
    private String updateAccount;
    private String chargeName;
    private String createName;
}
