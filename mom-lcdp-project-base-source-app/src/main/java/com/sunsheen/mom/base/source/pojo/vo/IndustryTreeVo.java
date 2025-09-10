package com.sunsheen.mom.base.source.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class IndustryTreeVo {
    private String value;
    private String label;
    private List<IndustryTreeVo> children;
    private ComponentTreeVo menus;
}
