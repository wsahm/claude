package com.sunsheen.mom.task.pojo.enums;

public enum TableNameEnum {
    TASK("portal_task_info"),
    STORY("portal_story_info"),
    EPIC("portal_epic_info"),
    FEEDBACK("portal_feedback_info");

    private final String value;

    TableNameEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
