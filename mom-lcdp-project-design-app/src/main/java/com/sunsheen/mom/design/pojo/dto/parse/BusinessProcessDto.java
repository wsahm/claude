package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

@Data
public class BusinessProcessDto {
    private DiagramDto dataFlowDiagram;
    private String name;
    private DiagramDto processDiagram;
}
