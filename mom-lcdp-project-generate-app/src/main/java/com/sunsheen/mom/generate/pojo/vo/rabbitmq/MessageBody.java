package com.sunsheen.mom.generate.pojo.vo.rabbitmq;

import lombok.Data;

@Data
public class MessageBody {

    /**
     * 项目英文名
     */
    private String projectName;

    /**
     * 项目中文名字
     */
    private String projectAsName;

    /**
     * 物质编码
     */
    private String code;

    /**
     * 物质编码对应的中文名
     */
    private String name;

    /**
     * 创建者
     */
    private String creator;

    /**
     * 创建时间
     */
    private long dateTime;

}
