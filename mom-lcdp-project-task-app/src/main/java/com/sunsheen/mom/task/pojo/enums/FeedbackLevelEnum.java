package com.sunsheen.mom.task.pojo.enums;

public enum FeedbackLevelEnum {
    LOW(1, "低"),
    MEDIUM(2, "中"),
    HIGH(3, "高"),
    HIGHEST(4, "最高");

    private final int value;
    private final String descp;

    FeedbackLevelEnum(int value, String descp) {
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
        for (FeedbackLevelEnum level : FeedbackLevelEnum.values()) {
            if (level.getValue() == value) {
                return level.getDescp();
            }
        }
        return null;
    }
}
