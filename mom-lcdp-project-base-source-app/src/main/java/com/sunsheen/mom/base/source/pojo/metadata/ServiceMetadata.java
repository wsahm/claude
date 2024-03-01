package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 对象->服务实体
 */
@Data
@AllArgsConstructor
public class ServiceMetadata extends BaseMetadata<ServiceMetadata.Meta,ServiceMetadata.Reference, ServiceMetadata.Source> {

    /**
     * 逻辑流下的组件信息
     */
    public List<ServiceCompMetadata> component;

    @Data
    public static class Meta extends BaseMetadata.Meta {

        /**
         * 类型:内部接口/外部接口
         */
        private String type;

        /**
         * 地址
         */
        private String addr;
        /*
        *参数属性
        */
        private List<Attribute> args;
        /*
         *返回值
         */
        private String ret;
    }
    @Data
    public static class Reference extends BaseMetadata.Reference{
        /*
         *服务于服务构件的关联关系
         */
        private List<ServiceCompMetadata> serviceComps;
    }

    @Data
    public static class Source {

        /**
         * 类型:内部接口/外部接口
         */
        private String type;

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
