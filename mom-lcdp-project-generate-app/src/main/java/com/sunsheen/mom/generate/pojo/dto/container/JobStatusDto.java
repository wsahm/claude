package com.sunsheen.mom.generate.pojo.dto.container;

import lombok.Data;

@Data
public class JobStatusDto {
    private String msg;
    private Integer percentage;
    private Integer status;
}
