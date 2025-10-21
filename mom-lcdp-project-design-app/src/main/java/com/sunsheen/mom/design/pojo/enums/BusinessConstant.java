package com.sunsheen.mom.design.pojo.enums;

import lombok.Getter;

@Getter
public enum BusinessConstant {
    USE_CASE_ANALYSIS("SE.UA", "用例分析"),
    PROCESS("SE.FA", "操作流分析"),
    FUNCTION("FMD", "功能分析"),
//    ROLE_PERMISSION("NPYX", "角色权限分析"),
    DATA_FLOW("DFD1D", "数据流分析"),
//    ENTITY("ERD", "实体分析"),
    TIME_SEQUENCE("SE.TIA", "时序交互分析");

    private final String code;
    private final String name;

    BusinessConstant(String code, String description) {
        this.code = code;
        this.name = description;
    }

}
