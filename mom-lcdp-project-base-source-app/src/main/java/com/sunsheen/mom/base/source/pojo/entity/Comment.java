package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class Comment {
    private String commId;
    private String commContent;
    private String libId;
    private String libType;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
}
