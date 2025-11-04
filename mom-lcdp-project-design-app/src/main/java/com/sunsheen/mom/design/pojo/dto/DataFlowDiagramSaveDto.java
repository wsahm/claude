package com.sunsheen.mom.design.pojo.dto;

import lombok.Data;

@Data
public class DataFlowDiagramSaveDto {
    private String id;
    /**
     * 场景Id
     */
    private String sceneId;
    /**
     * DFD1图
     */
    private String dfd1DrawioContent;
}
