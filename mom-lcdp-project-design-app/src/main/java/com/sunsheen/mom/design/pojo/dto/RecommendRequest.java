package com.sunsheen.mom.design.pojo.dto;

import lombok.Data;

import java.util.List;

@Data
public class RecommendRequest {
    private List<String> resourceCode;
    private String projectName;
}
