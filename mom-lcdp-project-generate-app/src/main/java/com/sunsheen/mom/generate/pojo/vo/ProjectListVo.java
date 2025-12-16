package com.sunsheen.mom.generate.pojo.vo;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.sunsheen.mom.generate.pojo.dto.view.TreeViewDto;

import lombok.Data;

@Data
public class ProjectListVo {

    public final static String SOURCE_TYPE_WORKSPACE = "workspace";

    public final static String SOURCE_TYPE_GOGS = "gogs";

    /**
     * 工程名字
     */
    private String projectAsName;

    /**
     * 工程唯一标识
     */
    private String projectName;

    /**
     * 工程描述
     */
    private String description;

    /**
     * 工程来源
     */
    private String sourceType = SOURCE_TYPE_WORKSPACE;

    /**
     * 图标存放地点.
     */
    private String icon;

    /**
     * 创建时间
     */
    private long createTime;

    /**
     * 用户信息
     */
    private String creator;

    /**
     * 更新时间
     */
    private long updateTime;

    /**
     * 父工程
     */
    private String parent;

    /**
     * 项目绑定的地址
     */
    private String url;

    /**
     * 项目指定的网关地址
     */
    private String gatewayUrl;

    /**
     * 项目指定的iam地址
     */
    private String iamUrl;

    /**
     * 项目后端地址
     */
    private String serviceUrl;

    /**
     * 工程内的结构
     */
    private Set<TreeViewDto> structure;

    /**
     * 场景数量
     */
    private Integer cjCnt;

    /**
     * 场景单元数量
     */
    private Integer dyCnt;

    /**
     * 一级域名名称简称
     */
    private List<String> domainList;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectListVo)) return false;
        ProjectListVo that = (ProjectListVo) o;
        return Objects.equals(projectName, that.projectName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(projectName);
    }
}
