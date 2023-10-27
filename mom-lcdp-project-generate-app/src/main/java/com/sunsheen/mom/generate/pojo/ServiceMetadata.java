package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseAttributeMetadata;
import com.sunsheen.mom.generate.pojo.base.BaseMetaMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 对象->服务实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceMetadata extends BaseMetaMetadata {

    private Source source;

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
    public static class Attribute extends BaseAttributeMetadata {

    }
}
