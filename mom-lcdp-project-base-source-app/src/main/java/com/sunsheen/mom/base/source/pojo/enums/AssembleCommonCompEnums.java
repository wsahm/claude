package com.sunsheen.mom.base.source.pojo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AssembleCommonCompEnums {
    PARAMS("params", "传入参数"),
    RETURN("return", "返回值"),
    FOR("for", "For循环"),
    IF("if", "条件参数"),
    CUSTOMIZE("customize", "自定义参数")
    ;
    private String code;
    private String name;

    public static AssembleCommonCompEnums getByCode(String code) {
        for (AssembleCommonCompEnums item : AssembleCommonCompEnums.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }
}
