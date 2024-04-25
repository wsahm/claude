package com.sunsheen.mom.common.pojo.metadata.component;

import java.util.List;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * 页面构件
 */
@Data
public class PageCompMetadata extends BaseCompMetadata<PageCompMetadata.Reference, BaseMetadata.Source> {

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 页面组件与页面逻辑流绑定关系
         */
        public List<String> pageFlow;

        /**
         * 页面组件与虚服务绑定关系
         */
        public List<String> service;
    }
}
