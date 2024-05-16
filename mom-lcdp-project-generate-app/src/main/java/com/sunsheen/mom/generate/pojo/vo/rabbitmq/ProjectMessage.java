package com.sunsheen.mom.generate.pojo.vo.rabbitmq;

import lombok.Data;

@Data
public class ProjectMessage {

    /**
     * 项目英文名
     */
    private String projectName;

    /**
     * 项目中文名字
     */
    private String projectAsName;

    /**
     * 操作类型
     */
    private String type;

    /**
     * 创建者
     */
    private String creator;

    /**
     * 创建时间
     */
    private long dateTime;
}
