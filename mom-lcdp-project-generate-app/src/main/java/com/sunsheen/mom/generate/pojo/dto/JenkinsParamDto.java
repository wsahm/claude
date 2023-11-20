package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

@Data
public class JenkinsParamDto {

    private String projectName;

    private String deployVersion;

    private String gitCommitId;

    private String creator;

    private String description;
}
