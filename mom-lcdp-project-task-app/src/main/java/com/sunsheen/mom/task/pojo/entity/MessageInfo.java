package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageInfo {
    private String messageId;
    private String receiverAccount;
    private String messageContent;
    private int isRead = 0;
    private LocalDateTime createTime = LocalDateTime.now();
}
