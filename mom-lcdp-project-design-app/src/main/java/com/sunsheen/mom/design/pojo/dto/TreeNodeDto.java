package com.sunsheen.mom.design.pojo.dto;

import lombok.Data;

import java.util.List;

// 定义树对象
@Data
public class TreeNodeDto {
    String type;  // 表示场景还是用例图
    String id; // id
    String name; // 名称
    String parent_id; // 父节点id
    Boolean checked; // 是否选中
    List<TreeNodeDto> children_list; // 子节点
}
