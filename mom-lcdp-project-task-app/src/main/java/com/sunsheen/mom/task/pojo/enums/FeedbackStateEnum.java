package com.sunsheen.mom.task.pojo.enums;

public enum FeedbackStateEnum {
    INITIAL(0, "未开始"),
    IN_EXECUTION(1, "进行中"),
    COMPLETED(2, "已完成"),
    ERROR(3, "异常");

    private final int value;
    private final String descp;

    FeedbackStateEnum(int value, String descp) {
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
        for (FeedbackStateEnum state : FeedbackStateEnum.values()) {
            if (state.getValue() == value) {
                return state.getDescp();
            }
        }
        return null;
    }
}
