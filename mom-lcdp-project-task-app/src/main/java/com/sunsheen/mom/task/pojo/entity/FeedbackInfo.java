package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class FeedbackInfo {
    private String feedbackId;
    private String feedbackName;
    private String feedbackCode;
    private String feedbackDesc;
    private String feedbackType;
    private Integer feedbackSeverity;
    private Integer feedbackLevel;
    private Integer feedbackState;
    private String chargeAccount;
    private String startTime;
    private String endTime;
    private String createAccount;
    private String createTime;
    private String projectId;
    private String updateAccount;
    private String chargeName;
    private String createName;
}
