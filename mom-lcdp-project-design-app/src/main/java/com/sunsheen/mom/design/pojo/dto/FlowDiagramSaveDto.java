package com.sunsheen.mom.design.pojo.dto;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class FlowDiagramSaveDto {
    /**
     * 流程图Id
     */
    private String flowDiagramId;
    /**
     * 图表内容
     */
    private String content;
    /**
     * 对应用例图Id
     */
    private String useCaseDiagramId;
}
