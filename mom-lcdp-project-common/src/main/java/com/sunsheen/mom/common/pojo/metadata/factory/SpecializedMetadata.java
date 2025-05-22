package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;


/**
 * 工厂模型专业文件格式定义
 */
@Data
public class SpecializedMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, SpecializedMetadata.Source> {
    @Data
    public static class Source extends BaseMetadata.Source {
        private Long specializedId;
        private String specializedName;
        private Integer seq;
    }
}
