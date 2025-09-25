package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class BusinessObjectDto {
    private String name;
    private String description;
    private List<DataItemDto> items;
}
