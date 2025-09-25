package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class SpecialityDto {
    private String name;
    private List<FactoryDto> factories;
}
