package com.sunsheen.mom.tj.sdk.pojo.dto;

import lombok.Data;

@Data
public class PageDto {
    /**
     * 页面ID
     */
    private String page_id;
    /**
     * 页面名称
     */
    private String page_name;
    /**
     * 场景ID
     */
    private String app_service_id;

    private PageContent page_content;

    @Data
    public class PageContent {
        /**
         * 页面配置
         */
        private String page_config;
        /**
         * 页面ID
         */
        private String page_id;
    }
}
