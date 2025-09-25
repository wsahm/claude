package com.sunsheen.mom.design.pojo.enums;

import lombok.Getter;

@Getter
public enum ProductionControlEnums {
    VIEW_ANALYS("VA", "视图分析"),
    VIEW_DESIGN("VD", "视图设计");

    private final String code;
    private final String name;

    ProductionControlEnums(String code, String description) {
        this.code = code;
        this.name = description;
    }

}
