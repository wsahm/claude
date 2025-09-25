package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class OperationControlAreaDto {
    private String name;
    private List<OperationControlUnitDto> operationControlUnits;
}
