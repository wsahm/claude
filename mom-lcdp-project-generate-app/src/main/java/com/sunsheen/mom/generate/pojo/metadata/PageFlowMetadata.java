package com.sunsheen.mom.generate.pojo.metadata;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 页面逻辑流文件格式定义
 */

@Data
public class PageFlowMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, PageFlowMetadata.Source> {

    public List<PageFlowCompMetadata> component;

    @Data
    public static class Source extends BaseMetadata.Source {
        /**
         * 来源
         */
        private String original;

        private String methodName;

        private Map<String, Object> graphData;

        private Map<String, Object> globalData;

        private Map<String, Object> flowArgumentsData;

        private Map<String, Object> nodesDescription;

        private Map<String, Object> returnJSON;

        private Map<String, Object> judgeIndex;

        private JsMethodMetadata jsMethod;

        private List<String> pageFlows;
    }
}
