package com.sunsheen.mom.generate.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class PageMenuConfig {
    private Integer code;
    private Integer status;
    private String msg;
    private String traceId;
    private List<PageMenu> data;

    @Data
    public static class PageMenu {
        private String id;
        private String text;
        private String iconCls;
        private Boolean checkbox = false;
        private Boolean expanded = false;
        private Boolean checked = false;
        private Boolean leaf = false;
        private List<PageMenu> children;
        private PageMenuData data;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PageMenuData {
            private String url;
        }
    }
}
