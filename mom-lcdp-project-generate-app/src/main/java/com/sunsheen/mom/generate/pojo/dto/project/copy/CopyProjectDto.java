package com.sunsheen.mom.generate.pojo.dto.project.copy;

import lombok.Data;

@Data
public class CopyProjectDto {
    private String projectName;
    private String targetProjectName;
    private String targetProjectAsName;
    private String targetProjectDesc;
    private String targetProjectDeployNodes;
}
