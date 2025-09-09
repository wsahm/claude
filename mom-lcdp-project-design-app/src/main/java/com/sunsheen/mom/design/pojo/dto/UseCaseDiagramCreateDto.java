package com.sunsheen.mom.design.pojo.dto;

import lombok.Data;

import java.util.List;

@Data
public class UseCaseDiagramCreateDto {
    /**
     * 场景Id
     */
    private String sceneId;
    /**
     * 场景单元Ids
     */
    private List<Long> sceneUnitId;
    /**
     * 用例图Id
     */
    private String  useCaseDiagramId;

}
