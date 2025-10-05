package com.sunsheen.mom.base.source.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class ReconTemplateCommonCompVo {
    private String id;
    private String name;
    private String version;
    private String code;
    private String description;
    private List<ReconTemplateCommonCompVo> children;
    private Long num;
    private Long componentCount;
}
