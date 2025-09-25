package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class DiagramDto {
    private String name;
    private List<EdgeDto> edges;
    private List<NodeDto> nodes;
}
