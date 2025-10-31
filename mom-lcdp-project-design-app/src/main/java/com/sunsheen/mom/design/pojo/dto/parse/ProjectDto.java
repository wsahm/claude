package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class ProjectDto {
    private String name;
    private List<BusinessObjectDto> objects;
    private List<RoleDto> roles;
    private List<SpecialityDto> specialities;
    private List<OperationControlAreaDto> operationControlAreas;
    private List<DiagramDto> operationControlViews;
    private List<OperationControlIndicatorDto> operationControlIndicators;
}
