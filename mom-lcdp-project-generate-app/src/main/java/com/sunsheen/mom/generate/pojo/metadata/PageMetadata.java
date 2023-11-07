package com.sunsheen.mom.generate.pojo.metadata;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageCompMetadata;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 页面文件格式定义
 */
@Data
public class PageMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, PageMetadata.Source> {

    public List<PageCompMetadata> component;

    @Data
    public static class Source extends BaseMetadata.Source {

        private String version;

        private List<Map<String, Object>> componentsMap;

        private List<Map<String, Object>> componentsTree;

        private Map<String, Object> i18n;
    }
}
