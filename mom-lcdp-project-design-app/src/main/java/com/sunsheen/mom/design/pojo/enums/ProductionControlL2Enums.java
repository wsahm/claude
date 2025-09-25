package com.sunsheen.mom.design.pojo.enums;

import lombok.Getter;

@Getter
public enum ProductionControlL2Enums {
    USE_CASE_ANALYSIS("SE.UA.ENT", "用例分析"),
    ENTITY("ERD.ENT", "实体分析"),
    TIME_SEQUENCE("SE.TIA.ENT", "时序交互分析");

    private final String code;
    private final String name;

    ProductionControlL2Enums(String code, String description) {
        this.code = code;
        this.name = description;
    }

}
