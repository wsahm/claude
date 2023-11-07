package com.sunsheen.mom.generate.pojo.metadata.component;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import lombok.Data;

import java.util.List;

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
