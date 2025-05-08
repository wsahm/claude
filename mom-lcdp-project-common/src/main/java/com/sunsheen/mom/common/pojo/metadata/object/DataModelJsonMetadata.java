package com.sunsheen.mom.common.pojo.metadata.object;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.Data;

/**
 * 数据模型JSON
 */
@Data
public class DataModelJsonMetadata
		extends BaseMetadata<DataModelJsonMetadata.Meta, DataModelJsonMetadata.Reference , DataModelJsonMetadata.Source> {

	@Data
	public static class Meta extends BaseMetadata.Meta {
		/**
		 * 文件存放在后端工程何处，默认为src/main/resources
		 */
		private String path = "src/main/resources";
		/**
		 * 从已有后端工程初始化时设置
		 */
		private String fileName;
	}

	
	@Data
	public static class Source extends BaseMetadata.Source {
		private String original;

		private String content;
	}

}
