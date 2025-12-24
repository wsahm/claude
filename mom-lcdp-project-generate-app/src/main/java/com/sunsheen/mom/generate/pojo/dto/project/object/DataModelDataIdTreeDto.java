package com.sunsheen.mom.generate.pojo.dto.project.object;

import lombok.Data;

import java.util.List;

@Data
public class DataModelDataIdTreeDto {
    private String code;
    private String name;
    private List<DataModelDataIdTreeDto> children;
}
