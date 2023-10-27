package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseMetaMetadata;
import com.sunsheen.mom.generate.pojo.base.BasePageImportMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 页面逻辑流文件格式定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageFlowMetadata extends BaseMetaMetadata {

    /**
     * 存放引用关系
     */
    public Import imports;

    /**
     * 存放页面逻辑流本体内容
     */
    public Map<String, Object> source;

    @Data
    public static class Import extends BasePageImportMetadata {

    }
}
