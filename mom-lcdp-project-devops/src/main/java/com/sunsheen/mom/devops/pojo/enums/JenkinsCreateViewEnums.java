package com.sunsheen.mom.devops.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@AllArgsConstructor
public enum JenkinsCreateViewEnums {
    /**
     * 显示简单列表。你可以从中选择任务来显示在某个视图中
     */
    LIST_VIEW("hudson.model.ListView"),
    /**
     * 该视图自动显示当前用户有权限访问的任务
     */
    MY_VIEW("hudson.model.MyView"),
    ;

    private String mode;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static JenkinsCreateViewEnums fromCode(String mode) {
        return Arrays.stream(JenkinsCreateViewEnums.values())
                .filter(e -> e.mode.equalsIgnoreCase(mode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效的Jenkins视图创建模式：" + mode));
    }

    @Override
    public String toString() {
        return mode;
    }
}
