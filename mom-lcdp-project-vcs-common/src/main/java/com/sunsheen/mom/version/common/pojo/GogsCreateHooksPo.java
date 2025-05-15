package com.sunsheen.mom.version.common.pojo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class GogsCreateHooksPo {

    public final static String HOOK_TYPE_GOGS_VALUE = "gogs";
    public final static String HOOK_TYPE_SLACK_VALUE = "slack";
    public final static String HOOK_TYPE_DISCORD_VALUE = "discord";
    public final static String HOOK_TYPE_DINGTALK_VALUE = "dingtalk";

    public final static String HOOK_EVENT_PUSH_VALUE = "push";
    public final static String HOOK_EVENT_RELEASE_VALUE = "release";

    public final static String HOOK_CONFIG_CONTENT_TYPE_JSON_VALUE = "json";

    /**
     * 钩子类型(gogs)
     */
//    @JsonProperty("private")
    private String type;

    /**
     * 是否立即生效
     */
    private boolean active;

    /**
     * 钩子参数配置
     */
    private Config config;

    /**
     * 触发事件
     */
    private List<String> events;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Config {

        /**
         * 回调地址
         */
        private String url;

        /**
         * 数据格式
         */
        @JSONField(name = "content_type")
        private String contentType;
    }
}
