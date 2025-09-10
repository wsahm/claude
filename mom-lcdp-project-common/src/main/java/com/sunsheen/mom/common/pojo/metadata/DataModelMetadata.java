package com.sunsheen.mom.common.pojo.metadata;

import java.util.List;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * 数据模型
 */
@Data
public class DataModelMetadata
		extends BaseMetadata<DataModelMetadata.Meta, DataModelMetadata.Reference , DataModelMetadata.Source> {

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
	public static class Reference extends BaseMetadata.Reference {
		/**
		 * 逐步删除，关联关系应该放父级，统一
		 */
		@Deprecated 
		private List<String> unit;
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
		private String original;

		private String content;
	}

	

}
