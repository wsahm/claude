package com.sunsheen.mom.base.source.pojo.enums;

public enum ConflictType {
    NORMAL("normal"),
    NORMAL_TEXT("正常"),
    NOT_FOUND("none"),
    NOT_FOUND_TEXT("库中缺失项"),
    VERSION_INCONSISTENCY("inconsistent"),
    VERSION_INCONSISTENCY_TEXT("版本不一致");
    private final String value;

    private ConflictType(String value) {
        this.value = value;
    }

    public String toString() {
        return this.value;
    }
}
