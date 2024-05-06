package com.sunsheen.mom.base.source.pojo.enums;

import java.util.Optional;

public enum ConflictType {
    NORMAL("normal", "正常"),
    NOT_FOUND("none", "库中缺失项"),
    VERSION_INCONSISTENCY("inconsistent", "版本不一致"),
    @Deprecated
    NORMAL_TEXT(null, "正常"),
    @Deprecated
    NOT_FOUND_TEXT(null, "库中缺失项"),
    @Deprecated
    VERSION_INCONSISTENCY_TEXT(null, "版本不一致");
    private final String code;
    private final String value;

    ConflictType(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public String toString() {
        return Optional.ofNullable(code).orElse(value);
    }
}
