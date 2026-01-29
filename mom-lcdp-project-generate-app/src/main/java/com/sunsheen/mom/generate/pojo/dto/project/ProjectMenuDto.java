package com.sunsheen.mom.generate.pojo.dto.project;

import lombok.Data;

import java.util.List;

@Data
public class ProjectMenuDto {
    /**
     * 子菜单集合
     */
    private List<ProjectMenuDto> children;

    /**
     * 父菜单名称
     */
    private String parentName;

    /**
     * 菜单唯一ID（顶级菜单/根节点可为空字符串）
     */
    private String id;

    /**
     * 菜单前端显示名称
     */
    private String text;

    /**
     * 菜单排序值（用于前端菜单排序展示）
     */
    private Integer sort;

    /**
     * 菜单图标样式类名
     */
    private String iconCls;

    /**
     * 菜单类型（1：菜单节点，可扩展其他类型）
     */
    private Integer type;

    /**
     * 菜单关联页面名称
     */
    private String pageName;

    /**
     * 路由类型（预留字段，无值则为空字符串）
     */
    private String routeType;

    /**
     * 父菜单ID（顶级菜单无父节点可为空字符串，维护层级关系）
     */
    private String parentId;

    /**
     * 菜单关联页面唯一编码
     */
    private String pageCode;
}
