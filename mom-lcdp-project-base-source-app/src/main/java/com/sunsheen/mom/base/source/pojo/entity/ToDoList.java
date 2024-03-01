package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class ToDoList {
    private String id;
    private String libCode;
    private String libType;
    private String storePath;
    private String isDeal;
    private String resName;
    private String createdBy;
    private String username;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
}
