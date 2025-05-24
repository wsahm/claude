package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * 域/子域存储格式
 */
@Data
public class DomainMetadata extends BaseMetadata<BaseMetadata.Meta, DomainMetadata.Reference, DomainMetadata.Source> {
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
