package com.sunsheen.mom.generate.pojo.metadata.component;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import lombok.Data;

import java.util.List;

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
