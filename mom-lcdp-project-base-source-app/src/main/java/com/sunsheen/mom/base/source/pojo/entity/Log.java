package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class Log {
    private String logId;
    private String logContent;
    private String loggedBy;
    private String logTime;
    private String logIp;
    private String logType;
    private String logLibType;
    private String logLibId;
}
