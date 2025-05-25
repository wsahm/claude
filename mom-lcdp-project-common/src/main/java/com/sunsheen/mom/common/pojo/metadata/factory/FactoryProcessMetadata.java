package com.sunsheen.mom.common.pojo.metadata.factory;

import java.util.Map;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * 工厂业务流程
 * @author zhengfan
 * @date 2025年5月25日
 */
@Data
public class FactoryProcessMetadata extends BaseMetadata<BaseMetadata.Meta, FactoryProcessMetadata.Reference, FactoryProcessMetadata.Source> {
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
		/**
		 * 业务流程图数据
		 */
		private Map<String, Object> flow;
	}
}
