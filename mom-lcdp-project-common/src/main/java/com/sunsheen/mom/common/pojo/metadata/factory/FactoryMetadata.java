package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

/**
 * 工厂模型工厂文件格式定义
 */
@Data
public class FactoryMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, FactoryMetadata.Source> {
    @Data
    public static class Source extends BaseMetadata.Source {
        private Long factoryId;
        private String factoryName;
        private Integer seq;
    }
}
