package com.sunsheen.mom.task.pojo.enums;

public enum FeedbackSeverityEnum {
    SUGGEST(1, "建议"),
    NORMAL(2, "一般"),
    SERIOUS(3, "严重"),
    DEADLY(4, "致命");

    private final int value;
    private final String descp;

    FeedbackSeverityEnum(int value, String descp) {
        this.value = value;
        this.descp = descp;
    }

    public int getValue() {
        return value;
    }

    public String getDescp() {
        return descp;
    }

    public static String getDescriptionByValue(int value) {
        for (FeedbackSeverityEnum severity : FeedbackSeverityEnum.values()) {
            if (severity.getValue() == value) {
                return severity.getDescp();
            }
        }
        return null;
    }
}
