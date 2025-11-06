package com.sunsheen.mom.design.pojo.enums;

import lombok.Getter;

@Getter
public enum PageDesignEnums {
    VIEW("ENTVIEW", "视图");
//    PLOGIC("ENTPLOGIC", "页面逻辑"),
//    BLOGIC("ENTBLOGIC", "业务逻辑");

    private final String code;
    private final String name;

    PageDesignEnums(String code, String description) {
        this.code = code;
        this.name = description;
    }

}
