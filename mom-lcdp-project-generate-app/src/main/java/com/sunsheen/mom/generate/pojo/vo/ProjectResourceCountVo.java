package com.sunsheen.mom.generate.pojo.vo;

import lombok.Data;

@Data
public class ProjectResourceCountVo {
    private String name;
    private Integer count;

    public ProjectResourceCountVo(String name, int count) {
        this.name = name;
        this.count = count;
    }
}
