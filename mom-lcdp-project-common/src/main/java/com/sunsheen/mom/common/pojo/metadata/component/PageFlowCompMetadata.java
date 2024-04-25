package com.sunsheen.mom.common.pojo.metadata.component;

import java.util.List;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * 页面逻辑流构件
 */
@Data
public class PageFlowCompMetadata extends BaseCompMetadata<PageFlowCompMetadata.Reference, BaseMetadata.Source> {

    @Data
    public static class Reference extends BaseMetadata.Reference {

        /**
         * 页面逻辑流构件与虚服务绑定关系
         */
        private List<String> service;
    }
}
