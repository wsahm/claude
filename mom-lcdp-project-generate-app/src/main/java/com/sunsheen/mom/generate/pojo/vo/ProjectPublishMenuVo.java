package com.sunsheen.mom.generate.pojo.vo;

import lombok.Data;

import java.util.List;

/**
 * 项目发布菜单VO
 */
@Data
public class ProjectPublishMenuVo {
    /**
     * 菜单ID
     */
    private String id;

    /**
     * 菜单文本
     */
    private String text;

    /**
     * 图标类
     */
    private String iconCls;

    /**
     * 是否为叶子节点
     */
    private Boolean leaf;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 子菜单
     */
    private List<ProjectPublishMenuVo> children;

    private Data data;

    private Boolean checkbox;

    private Boolean checked;

    private Boolean expanded;

    @lombok.Data
    public static class Data {
        private String url;
    }
}