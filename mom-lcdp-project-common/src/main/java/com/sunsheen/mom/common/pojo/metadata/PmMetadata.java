package com.sunsheen.mom.common.pojo.metadata;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 作业流文件格式定义
 */
@Data
public class PmMetadata extends BaseMetadata<BaseMetadata.Meta, PmMetadata.Reference, PmMetadata.Source> {
    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 主业务域
         */
        private String mainBizDomain;
        /**
         * 主业务域类型
         */
        private String mainBizDomainType;
    }

    @Data
    public static class Source extends BaseMetadata.Source {
        private String content;
    }
}
