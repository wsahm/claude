package com.sunsheen.mom.generate.pojo.dto.container;

import lombok.Data;

@Data
public class CreateProjectDto {
    private String projectName;
    private String projectAsName;
    private String memo;
    /**
     * 项目的仓库地址
     */
    private String gitUrl;
}
