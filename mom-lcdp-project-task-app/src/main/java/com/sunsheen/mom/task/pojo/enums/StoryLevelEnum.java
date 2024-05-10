package com.sunsheen.mom.task.pojo.enums;

public enum StoryLevelEnum {
    LOW(1, "低"),
    MEDIUM(2, "中"),
    HIGH(3, "高"),
    HIGHEST(4, "最高");

    private final int value;
    private final String descp;

    StoryLevelEnum(int value, String descp) {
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
        for (StoryLevelEnum level : StoryLevelEnum.values()) {
            if (level.getValue() == value) {
                return level.getDescp();
            }
        }
        return null;
    }
}
