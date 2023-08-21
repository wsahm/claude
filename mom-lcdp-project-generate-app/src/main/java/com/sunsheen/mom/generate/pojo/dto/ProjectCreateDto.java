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
     * 图标存放的文件地址
     */
    private String icon;

    /**
     * 工程模式
     */
    private String projectMode;

    /**
     * 领域
     */
    private String domain;

    /**
     * 描述
     */
    private String description;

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
