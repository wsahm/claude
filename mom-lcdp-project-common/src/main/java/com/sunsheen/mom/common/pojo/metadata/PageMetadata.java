package com.sunsheen.mom.common.pojo.metadata;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.enums.PageModeEnums;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 页面文件格式定义
 */
@Data
public class PageMetadata extends BaseMetadata<PageMetadata.Meta, PageMetadata.Reference, PageMetadata.Source> {
    @Data
    public static class Meta extends BaseMetadata.Meta {
    }

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 对象数据
         */
        private ObjectDataMetadata objectData;
        /**
         * 主业务域
         */
        private String mainBizDomain;
        /**
         * 主业务域类型
         */
        private String mainBizDomainType;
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

        private List<TableConfig> tableConfigs;
        /**
         * 页面开发模式
         */
        private PageModeEnums mode = PageModeEnums.ORDINARY;
    }

    @Data
    public static class TableConfig {
        private String tableId;
        private String tableName;
        private List<Field> fields;
        private List<TableConfig> fromTables;
    }
    @Data
    public static class Field {
        private String name;
        private String type;
        private String description;
        private boolean require;
        private Long length;
        private String componentType;
        private Integer precision;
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
