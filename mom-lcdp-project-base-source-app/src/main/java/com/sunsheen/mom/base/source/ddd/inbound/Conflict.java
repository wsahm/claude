package com.sunsheen.mom.base.source.ddd.inbound;

import lombok.Getter;

/**
 * 冲突 实体
 *
 * @author 2024/05/17
 */
public class Conflict {
    private String id;
    private Type type;

    // 冲突类型
    @Getter
    enum Type {
        NORMAL("normal", "正常"),
        NOT_FOUND("none", "库中缺失项"),
        VERSION_INCONSISTENCY("inconsistent", "版本不一致");
        private final String code;
        private final String value;

        Type(String code, String value) {
            this.code = code;
            this.value = value;
        }
    }
}
