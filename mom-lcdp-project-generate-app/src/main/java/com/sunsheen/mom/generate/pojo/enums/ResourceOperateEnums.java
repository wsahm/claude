package com.sunsheen.mom.generate.pojo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResourceOperateEnums {
    INSERT("insert", "新增"),
    UPDATE("update", "修改"),
    DELETE("delete", "删除");

    private String name;
    private String msg;
}
