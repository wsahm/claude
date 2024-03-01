package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.util.Map;

@Data
public class Node {
    //节点标识ID
    private String id;
    //节点显示
    private String label;
    //节点的类型
    private String type;
    //节点的数据
    private Map data;
}
