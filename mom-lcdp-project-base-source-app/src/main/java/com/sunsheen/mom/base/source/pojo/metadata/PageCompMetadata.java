package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 页面组件文件格式定义
 */
@Data
@AllArgsConstructor
public class PageCompMetadata extends BaseMetadata<PageCompMetadata.Meta, PageCompMetadata.Reference, Map<String, Object>> {

    @Data
    public static class Meta extends BaseMetadata.Meta{
        /**
         * 页面构件缩略图（Base64）
         */
        public String compView;
        /**
         * 页面构件Demo（演示图）
         */
        public String compDemo;

        public String npmAddr;

        public String orgCodeAddr;

        public List<PageCompMetadata> children;
    }
    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 页面组件与页面逻辑流绑定关系
         */
        public List<PageFlow> pageFlows;
    }

    @Data
    public static class PageFlow {

        /**
         * 页面逻辑流文件的编码
         */
        public String pageFlowCode;

    }
}
