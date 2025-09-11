package com.sunsheen.mom.design.pojo.dto;

import lombok.Data;

@Data
public class FlowDiagramTotalSaveDto {
    /**
     * 流程图Id
     */
    private String totalFlowDiagramId;
    /**
     * 图表内容
     */
    private String content;
    /**
     * 对应用例图Id
     */
    private String sceneId;
}
