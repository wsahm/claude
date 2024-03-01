package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 对象->数据对象的数据实体
 */
@Data
@AllArgsConstructor
public class DataMetadata extends BaseMetadata<BaseMetadata.Meta,BaseMetadata.Reference, DataMetadata.Source> {

    @Data
    public static class Source {
        private List<Attribute> attributes;
    }

    @Data
    public static class Attribute {
        /**
         * uuid
         */
        private String id;
        /**
         * 属性名称
         */
        private String name;
        /**
         * 属性类型
         */
        private String type;
    }

}
