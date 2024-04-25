package com.sunsheen.mom.common.pojo.metadata;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageCompMetadata;
import com.sunsheen.mom.common.pojo.metadata.component.PageComponentsTreeMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.FlowDataMetadata;

import lombok.Data;

/**
 * 页面文件格式定义
 */
@Data
public class PageMetadata extends BaseMetadata<BaseMetadata.Meta, PageMetadata.Reference, PageMetadata.Source> {

    public List<PageCompMetadata> component;

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 对象数据
         */
        private FlowDataMetadata objectData;
    }

    @Data
    public static class Source extends BaseMetadata.Source {
        /**
         * 来源
         */
        private String original;

        private String version;

        private List<Map<String, Object>> componentsMap;

        private List<PageComponentsTreeMetadata> componentsTree;

        private Map<String, Object> i18n;
    }
}
