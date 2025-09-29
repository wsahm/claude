package com.sunsheen.mom.design.pojo.enums;

import lombok.Getter;

@Getter
public enum PageDesignEnums {
    VIEW("VIEW.ENT", "视图"),
    PLOGIC("PLOGIC.ENT", "页面逻辑"),
    BLOGIC("BLOGIC.ENT", "业务逻辑"),
    TIME_SEQUENCE("SE.TIAP", "视图时序交互分析");

    private final String code;
    private final String name;

    PageDesignEnums(String code, String description) {
        this.code = code;
        this.name = description;
    }

}
