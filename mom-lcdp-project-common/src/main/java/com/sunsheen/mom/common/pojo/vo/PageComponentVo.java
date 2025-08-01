package com.sunsheen.mom.common.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class PageComponentVo {

    private String id;

    private String code;

    private String name;

    private String content;

    private String description;

    private String resourceType;

    private String whenToUse;

    private String version;

    private String icon;

    private Long updateTime;

    private Long createTime;

    private String projectName;

    private String uploader;

    private List<PageComponentVo> versionList;

}
