/**
 *
 */
package com.sunsheen.mom.common.pojo.metadata;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * @author zhengfan
 * @date 2025年5月16日
 */
public class ServiceAssembleMetadata
		extends BaseMetadata<BaseMetadata.Meta, ServiceAssembleMetadata.Reference, ServiceAssembleMetadata.Source> {

	@Data
	public static class Reference extends BaseMetadata.Reference {
		
	}

	@Data
	public static class Source extends BaseMetadata.Source {

		/**
		 * 来源
		 */
		private String original;

		/**
		 * 服务装配数据
		 */
		private String content;

	}

}
