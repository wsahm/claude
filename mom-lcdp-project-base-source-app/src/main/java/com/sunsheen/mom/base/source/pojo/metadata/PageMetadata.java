package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 页面文件格式定义
 */
@Data
@AllArgsConstructor
public class PageMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, Map<String, Object>> {


    /**
     * 页面下的组件信息
     */
    public List<PageCompMetadata> component;

    @Data
    public static class Service {

        /**
         * 虚服务文件的索引信息
         */
        public String serviceCode;

    }
}
