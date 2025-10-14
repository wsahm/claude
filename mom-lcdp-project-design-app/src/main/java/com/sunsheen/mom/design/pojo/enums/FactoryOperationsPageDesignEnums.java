package com.sunsheen.mom.design.pojo.enums;

import lombok.Getter;

@Getter
public enum FactoryOperationsPageDesignEnums {
    VIEW("VIEW", "视图"),
    PLOGIC("PLOGIC", "页面逻辑"),
    BLOGIC("BLOGIC", "业务逻辑");

    private final String code;
    private final String name;

    FactoryOperationsPageDesignEnums(String code, String description) {
        this.code = code;
        this.name = description;
    }

}
