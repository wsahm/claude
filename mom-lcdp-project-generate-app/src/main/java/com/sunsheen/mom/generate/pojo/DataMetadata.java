package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseMetadata;
import lombok.Data;

import java.util.List;

/**
 * 对象->数据对象的数据实体
 */
@Data
public class DataMetadata extends BaseMetadata<BaseMetadata.Reference, DataMetadata.Source> {

    @Data
    public static class Source extends BaseMetadata.Source {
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
