package com.sunsheen.mom.design.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DataModelJsonDto {
    private String id;
    private String name;
    private String type;
    private String description;
}
