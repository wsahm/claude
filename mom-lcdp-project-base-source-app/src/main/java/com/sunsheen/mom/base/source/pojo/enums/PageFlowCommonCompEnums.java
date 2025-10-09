package com.sunsheen.mom.base.source.pojo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PageFlowCommonCompEnums {
    START("start", "开始"),
    END("end", "结束"),
    JUDGMENT("judgment", "判断"),
    LOOP("loop", "循环"),
    LOCAL_START("localStart", "局部代码起始"),
    LOCAL_END("localEnd", "局部代码结束"),
    RETURN("return", "返回"),
    LOOP_END("loopEnd", "循环结束"),
    CUSTOMIZE("customize", "自定义"),
    ;
    private String code;
    private String name;

    public static PageFlowCommonCompEnums getByCode(String code) {
        for (PageFlowCommonCompEnums item : PageFlowCommonCompEnums.values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return null;
    }
}
