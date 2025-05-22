package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

/**
 * 工厂模型域文件格式定义
 */
@Data
public class RegionMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, RegionMetadata.Source> {
    @Data
    public static class Source extends BaseMetadata.Source {
        private Long regionId;
        private String regionName;
        private Integer seq;
    }
}
