package com.sunsheen.mom.common.pojo.metadata.factory;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

/**
 * 工厂模型专业文件格式定义
 */
@Data
public class SpecializedMetadata
		extends BaseMetadata<BaseMetadata.Meta, SpecializedMetadata.Reference, SpecializedMetadata.Source> {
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
