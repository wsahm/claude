package com.sunsheen.mom.${package-name}.pojo.dto;

import lombok.Data;

import java.util.Map;

@Data
public class SkySpacDto {
    /**
     * 名称
     */
    private String name;
    /**
     * 标签
     */
    private Map<String, String> tags;
    /**
     * 子级
     */
    private SkySpacDto children;
}
