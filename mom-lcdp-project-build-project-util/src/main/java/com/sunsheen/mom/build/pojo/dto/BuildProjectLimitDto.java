package com.sunsheen.mom.build.pojo.dto;

import lombok.Data;

@Data
public class BuildProjectLimitDto {
    private Integer page;
    private Integer limit;
    private String type;
}
