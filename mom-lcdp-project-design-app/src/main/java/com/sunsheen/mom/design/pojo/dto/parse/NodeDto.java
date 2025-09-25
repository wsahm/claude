package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class NodeDto {
    private String name;
    private String type;
    private String code;
    private Integer width;
    private Integer height;
    private Integer x;
    private Integer y;
    private List<EdgeRefDto> sourceEdges;
    private List<EdgeRefDto> targetEdges;
    // 活动图、流程图特有
    private List<NodeDto> children;
    // 用例图特有
    private UsecaseInfoDto usecaseInfo;
}
