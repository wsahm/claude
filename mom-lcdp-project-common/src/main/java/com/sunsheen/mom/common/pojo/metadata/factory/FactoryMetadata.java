package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * 工厂模型工厂文件格式定义
 */
@Data
public class FactoryMetadata extends BaseMetadata<BaseMetadata.Meta, FactoryMetadata.Reference, FactoryMetadata.Source> {
    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 需求id
         */
        private Long reqId;
        /**
         * 需求名
         */
        private String reqName;
    }
    
    @Data
	public static class Source extends BaseMetadata.Source {
		private String original;
	}
}
