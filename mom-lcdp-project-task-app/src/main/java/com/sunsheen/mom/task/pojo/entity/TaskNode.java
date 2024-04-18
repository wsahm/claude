package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class TaskNode {
    private String id;
    private String startDate;
    private String endDate;
    private String text;
    private String progress;
    private String parent;
    private Boolean open;
    private Integer isError;
    private String errorDesc;
    private String type;
}
