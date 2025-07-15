package com.sunsheen.mom.common.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum PageModeEnums {
    GENERATE_DB("generate_db", "自动生成表单"),
    ORDINARY("ordinary", "正常的生成先创建数据库，在绑定表单"),
    QUERY("query", "查询页面"),
    ;
    private final String code;
    private final String name;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static PageModeEnums fromCode(String code) {
        return Arrays.stream(PageModeEnums.values())
                .filter(e -> e.code.equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效的页面开发模式：" + code));
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
