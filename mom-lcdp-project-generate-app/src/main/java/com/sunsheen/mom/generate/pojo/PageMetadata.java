package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseMetadata;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 页面文件格式定义
 */
@Data
public class PageMetadata extends BaseMetadata<PageMetadata.Reference, PageMetadata.Source> {

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 页面与页面逻辑流绑定关系
         */
        public List<PageFlow> pageFlow;

        /**
         * 页面与虚服务绑定关系
         */
        private List<Service> service;
    }

    @Data
    public static class PageFlow {

        /**
         * 页面逻辑流文件的索引信息
         */
        public String pageFlowCode;

    }

    @Data
    public static class Service {

        /**
         * 虚服务文件的索引信息
         */
        public String serviceCode;

    }

    @Data
    public static class Source extends BaseMetadata.Source {

        private String version;

        private List<Map<String, Object>> componentsMap;

        private List<Map<String, Object>> componentsTree;

        private Map<String, Object> i18n;
    }
}
