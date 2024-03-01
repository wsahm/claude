package com.sunsheen.mom.base.source.pojo.enums;

public enum ResMgrStatus {
    TO_BE_SUBMITTED("00"),
    PENDING_APPROVAL("10"),
    RETURNED("11"),
    PASSED("20");

    private final String value;
    ResMgrStatus(String value) {
        this.value = value;
    }
    public String toString(){
        return this.value;
    }
}
