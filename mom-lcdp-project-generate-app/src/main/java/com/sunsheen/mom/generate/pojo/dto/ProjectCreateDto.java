package com.sunsheen.mom.generate.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectCreateDto {

    /**
     * 项目名称-英文名称
     */
    private String projectName;

    /**
     * 项目别名-汉语名称
     */
    private String projectAsName;

    /**
     * 描述
     */
    private String description;

    /**
     * 行业分类
     */
    private String industryClassification;

    /**
     * 项目状态(创建中,开发中,已完成)
     */
    private String state;

    /**
     * 关联用户信息
     */
    private String userId;

    /**
     * 创建时间-时间戳
     */
    private Long createTime;

    /**
     * 更新时间-时间戳
     */
    private Long updateTime;

}
