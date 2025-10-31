package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class OperationControlUnitDto {
    private String name;
    private String actionType;
    private String mainAction;
    private String description;
    private String formula;
    private String actors;
    private String indexes;
    private String area;

    private List<InputObjectDto> inputObjects;
    private List<InterfaceDto> interfaces;
    private List<OutputObjectDto> outputObjects;
}
