package com.sunsheen.mom.common.pojo.metadata;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 页面文件格式定义
 */
@Data
public class PageMetadata extends BaseMetadata<BaseMetadata.Meta, PageMetadata.Reference, PageMetadata.Source> {


    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 对象数据
         */
        private ObjectDataMetadata objectData;
    }

    @Data
    public static class Source extends BaseMetadata.Source {
        /**
         * 来源
         */
        private String original;
        
        private List<Script> scripts;
        
        private List<Map<String, Object>> page;
        
        private Map<String, Object> pageConfig;
        
        /**
         * 存储页面中组件类型与其对应的标识列表
         */
        private List<Type> types;
        /**
         * css内容
         */
        private String cssContent;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Script {
    	private String functionName;
    	private String path;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Type {
    	private String type;
    	
    	private List<String> keys;
    }
}
