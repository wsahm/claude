package com.sunsheen.mom.base.source.ddd.inbound;

import lombok.Getter;

@Getter
public enum InboundStatus {
    TO_BE_SUBMITTED("待提交"),
    APPROVAL_PENDING("待审批"),
    RETURNED("已退回"),
    PASSED("已通过");

    private final String name;

    InboundStatus(String name) {
        this.name = name;
    }
}
