package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.util.List;

@Data
public class TopologyMap {

    private List<Node> nodes;
    private List<Edge> edges;
}
