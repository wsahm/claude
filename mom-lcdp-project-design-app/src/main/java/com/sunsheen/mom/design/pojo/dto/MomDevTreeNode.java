package com.sunsheen.mom.design.pojo.dto;

import lombok.Data;

import java.util.List;

@Data
public class MomDevTreeNode {
    /**
     * 节点编码
     */
    private String code;

    /**
     * 节点名称
     */
    private String name;

    /**
     * 附件信息
     */
    private Attachment attachments;

    /**
     * 子节点列表
     */
    private List<MomDevTreeNode> children;

    /**
     * 所属工程名
     */
    private String projectName;

    /**
     * 推荐分数
     */
    private Double score;

}
