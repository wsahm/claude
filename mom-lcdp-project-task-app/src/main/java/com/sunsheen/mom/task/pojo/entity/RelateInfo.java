package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class RelateInfo {
    private String relateId;
    private String relateTableName;
    private String relateDataId;
    private String relatedTableName;
    private String relatedDataId;
    private String createAccount;
    private String createTime;
    private Integer isError;
    private String errorDesc;
}
