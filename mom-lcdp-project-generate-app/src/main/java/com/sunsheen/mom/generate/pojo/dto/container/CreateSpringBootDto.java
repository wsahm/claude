package com.sunsheen.mom.generate.pojo.dto.container;

import lombok.Data;

@Data
public class CreateSpringBootDto {
    private String projectName;
    private String runMode = "MOM";
    private String gitUrl;
    private String registryUrl;
    private String commitId;
    private String buildMode;
}
