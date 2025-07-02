package com.sunsheen.mom.base.source.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ProjectMetadataDto {

    private String projectName;

    private String projectAsName;

    private String projectMode;

    private String description;
}
