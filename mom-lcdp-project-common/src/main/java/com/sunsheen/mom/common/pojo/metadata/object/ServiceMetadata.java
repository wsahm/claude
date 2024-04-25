package com.sunsheen.mom.common.pojo.metadata.object;

import java.util.List;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * 对象->服务实体
 */


@Data
public class ServiceMetadata extends BaseMetadata<ServiceMetadata.Meta, BaseMetadata.Reference, ServiceMetadata.Source> {

    @Data
    public static class Meta extends BaseMetadata.Meta {

        /**
         * 接口类型,(in/out)
         */
        private String type;
    }

    @Data
    public static class Source extends BaseMetadata.Source {
        private String appCode;

        private String bind;

        /**
         * 属性字段
         */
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
    }
}
