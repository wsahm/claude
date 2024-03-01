package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 页面逻辑流文件格式定义
 */
@Data
@AllArgsConstructor
public class PageFlowCompMetadata extends BaseMetadata<PageFlowCompMetadata.Meta, PageFlowCompMetadata.Reference, Map<String, Object>> {

    @Data
    public static class Meta extends BaseMetadata.Meta{
        /**
         * 页面构件缩略图（Base64）
         */
        public String pageCompView;
        /**
         * 页面构件Demo（演示图base64）
         */
        public String pageCompDemo;
    }
    @Data
    public static class Reference extends BaseMetadata.Reference {

        /**
         * 页面逻辑流构件与虚服务绑定关系
         */
        private List<Service> services;
    }


    @Data
    public static class Service {

        /**
         * 虚服务的物资编码
         */
        public String serviceCode;

    }
}
