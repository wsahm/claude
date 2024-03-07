package com.sunsheen.mom.generate.pojo.metadata.object;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import lombok.Data;

import java.util.List;

/**
 * 对象->数据对象的数据实体
 */
@Data
public class DataMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, DataMetadata.Source> {

    @Data
    public static class Source extends BaseMetadata.Source {
        private List<Attribute> attribute;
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

        /**
         * 字段描述
         */
        private String description;
    }

}
