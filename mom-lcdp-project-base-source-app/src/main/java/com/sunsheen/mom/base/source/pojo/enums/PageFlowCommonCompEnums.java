package com.sunsheen.mom.base.source.pojo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PageFlowCommonCompEnums {
    START("start", "开始"),
    END("end", "结束")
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
