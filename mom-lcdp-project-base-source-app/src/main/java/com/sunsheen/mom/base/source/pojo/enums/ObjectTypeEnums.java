package com.sunsheen.mom.base.source.pojo.enums;

public enum ObjectTypeEnums {

    data("数据对象"),

    service("服务"),

    role("角色");


    private String value;

    ObjectTypeEnums(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
