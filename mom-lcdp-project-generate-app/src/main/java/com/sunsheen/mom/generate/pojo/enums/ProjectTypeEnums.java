package com.sunsheen.mom.generate.pojo.enums;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum ProjectTypeEnums {
    SEPARATE("separate", "前后端仓库是分离的", "%s-front", "%s-backend"),
    CONFORMITY("conformity", "前后端仓库是合并的", "web", "service"),
    ;

    private final String type;
    private final String name;
    private final String frontDirName;
    private final String backDirName;

    public String getFrontDirName(Object... params) {
        return String.format(frontDirName, params);
    }

    public String getBackDirName(Object... params) {
        return String.format(backDirName, params);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ProjectTypeEnums fromCode(String type) {
        return Arrays.stream(ProjectTypeEnums.values())
                .filter(e -> e.type.equalsIgnoreCase(type))
                .findFirst()
                .orElse(ProjectTypeEnums.SEPARATE);
    }

    @JsonValue
    public String getType() {
        return type;
    }
}
