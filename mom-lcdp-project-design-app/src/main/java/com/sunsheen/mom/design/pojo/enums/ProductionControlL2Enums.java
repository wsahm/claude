package com.sunsheen.mom.design.pojo.enums;

import lombok.Getter;

@Getter
public enum ProductionControlL2Enums {
    USE_CASE_ANALYSIS("ENTUA", "用例分析"),
    TIME_SEQUENCE("ENTTIA", "时序交互分析"),
    ENTITY("ENTERD", "实体分析");


    private final String code;
    private final String name;

    ProductionControlL2Enums(String code, String description) {
        this.code = code;
        this.name = description;
    }

}
