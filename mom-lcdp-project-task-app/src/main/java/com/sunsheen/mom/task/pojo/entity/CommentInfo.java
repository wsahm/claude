package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class CommentInfo {
    private String commentId;
    private String commentContent;
    private String commentAccount;
    private String commentName;
    private String commentTime;
    private String commentEditTime;
    private String commentParentId;
    private String commentParentAccount;
    private String commentParentName;
    private String relateTableName;
    private String relateId;
}
