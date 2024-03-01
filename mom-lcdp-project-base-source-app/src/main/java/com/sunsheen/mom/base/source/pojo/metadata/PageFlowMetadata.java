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
public class PageFlowMetadata extends BaseMetadata<BaseMetadata.Meta,PageFlowMetadata.Reference, Map<String, Object>> {

    @Data
    public static class Reference extends BaseMetadata.Reference {

        /**
         * 页面逻辑流与页面逻辑流构件的绑定关系
         */
        private List<PageFlowCompMetadata> pageFlowComps;
    }
    /**
     * 逻辑流下的组件信息
     */
    public List<PageFlowCompMetadata> component;


}
