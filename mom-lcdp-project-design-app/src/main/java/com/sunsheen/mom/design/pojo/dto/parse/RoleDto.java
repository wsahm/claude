package com.sunsheen.mom.design.pojo.dto.parse;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class RoleDto {
    @JsonProperty("name")
    private String roleName;
    @JsonProperty("code")
    private String roleCode;
    @JsonProperty("description")
    private String roleDescription;
    private String duty;
    private String businessScope;
    private String skillRequirements;
    private List<String> jobResponsibilities;
}
