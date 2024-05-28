package com.sunsheen.mom.task.pojo.entity;

import lombok.Data;

@Data
public class TaskEdge {
    private String id;
    private String source;
    private String target;
    private String type;
    private Integer isError;
    private String errorDesc;
}
