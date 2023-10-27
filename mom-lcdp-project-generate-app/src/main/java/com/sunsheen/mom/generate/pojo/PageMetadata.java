package com.sunsheen.mom.generate.pojo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.sunsheen.mom.generate.pojo.base.BaseMetaMetadata;
import com.sunsheen.mom.generate.pojo.base.BasePageImportMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 页面文件格式定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageMetadata extends BaseMetaMetadata {

    /**
     * 存放引用关系
     */
    public Import imports;

    /**
     * 存放页面本体内容
     */
    public Map<String, Object> source;

    @Data
    public static class Import extends BasePageImportMetadata {

        /**
         * 页面与页面逻辑流绑定关系
         */
        @JSONField(name = "page_flows")
        public List<PageFlow> pageFlows;

    }

    @Data
    public static class PageFlow {

        /**
         * 页面逻辑流文件的索引信息
         */
        @JSONField(name = "page_flow_index")
        public String pageFlowIndex;

    }
}
