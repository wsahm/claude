package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class EventInfo {
    private String eventId;
    private String eventType;
    private String eventContent;
    private String operateAccount;
    private String operateTime;
    private String relateTableName;
    private String relateId;
}
