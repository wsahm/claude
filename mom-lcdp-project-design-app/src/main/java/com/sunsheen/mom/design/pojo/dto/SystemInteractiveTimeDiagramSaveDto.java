package com.sunsheen.mom.design.pojo.dto;

import lombok.Data;

@Data
public class SystemInteractiveTimeDiagramSaveDto {
    /**
     * 时序交互图Id
     */
    private String id;
    /**
     * 图表内容
     */
    private String content;
    /**
     * 数据类型
     */
    private String type;
    /**
     * 对应用例图Id
     */
    private String systemUseCaseId;
}
