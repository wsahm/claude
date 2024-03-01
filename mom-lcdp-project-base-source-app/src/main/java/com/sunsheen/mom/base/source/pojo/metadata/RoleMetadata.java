package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 对象->角色的数据实体
 */
@Data
@AllArgsConstructor
public class RoleMetadata extends BaseMetadata<BaseMetadata.Meta,BaseMetadata.Reference, RoleMetadata.Source> {

    @Data
    public static class Source {
        /**
         * 属性字段
         */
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
