package com.sunsheen.mom.generate.pojo.dto.source;

import lombok.Data;

@Data
public class IndustryDto {
    private String id;
    private String industryName;
    private IndustryDto parent;
}
