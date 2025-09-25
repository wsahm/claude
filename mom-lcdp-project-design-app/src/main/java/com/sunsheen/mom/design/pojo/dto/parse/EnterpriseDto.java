package com.sunsheen.mom.design.pojo.dto.parse;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class EnterpriseDto {
    @JsonProperty("enterprises")
    private List<ProjectDto> projects;
}
