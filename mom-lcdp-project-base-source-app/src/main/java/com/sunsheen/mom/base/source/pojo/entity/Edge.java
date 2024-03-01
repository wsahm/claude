package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

@Data
public class Edge {
    //起始点
    private String source;
    //终点
    private String target;
    //连线的类型
    private String type;
}
