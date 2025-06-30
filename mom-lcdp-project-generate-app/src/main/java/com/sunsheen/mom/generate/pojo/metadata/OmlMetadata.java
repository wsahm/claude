package com.sunsheen.mom.generate.pojo.metadata;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * .oml文件实体
 */
@Data
public class OmlMetadata {

	/**
	 * key为物资编码
	 */
	private Map<String, Reference> reference;

	public OmlMetadata() {
		reference = new HashMap<>();
	}

	@Data
	@Builder
	@AllArgsConstructor
	public static class Reference {
		/**
		 * 自己的物质编码
		 */
		private String code;

		/**
		 * 自己的汉语名称
		 */
		private String name;

		/**
		 * 直属父级的物资编码
		 */
		private String belong;
		/**
		 * 来源
		 */
		private String original;

		/**
		 * 活动，为场景单元服务
		 */
		private String activity;
		/**
		 * 域，为场景服务
		 */
		private String domain;

		/**
		 * 为数据模型服务
		 */
		private DataModelMeta dataModelMeta;
		/**
		 * 数据模型（为模块服务，即模块关联哪些数据模型）
		 */
		private Set<String> model;
		
		/**
		 * 服务装配
		 */
		private List<String> services;

		/**
		 * 前置关系
		 */
		private String pre;
		/**
		 * 页面逻辑流(为页面服务)
		 */
		private List<String> pageFlow;

		/**
		 * 虚服务(为页面逻辑流和页面服务)
		 */
		private List<String> service;
		/**
		 * 创建时间戳
		 */
		private long createTime;

		public Reference() {
			pageFlow = new ArrayList<>();
			service = new ArrayList<>();
			dataModelMeta = new Reference.DataModelMeta();
			model = new HashSet<>();
		}

		public void addPageFlow(List<String> pageFlow) {
			this.pageFlow.addAll(pageFlow);
		}

		public void addService(List<String> service) {
			this.service.addAll(service);
		}

		@Data
		@NoArgsConstructor
		@AllArgsConstructor
		public static class DataModelMeta {
			private String path;

			private String fileName;

			private String namespace;

			private Set<DataObject> dataIds = new LinkedHashSet<>();

			/**
			 * @param path
			 * @param fileName
			 */
			public DataModelMeta(String path, String fileName) {
				super();
				this.path = path;
				this.fileName = fileName;
			}
		}

		@Data
		@NoArgsConstructor
		@AllArgsConstructor
		public static class DataObject {
			private String code;

			private String name;

			@Override
			public boolean equals(Object obj) {
				if (this == obj)
					return true;
				if (obj == null)
					return false;
				if (getClass() != obj.getClass())
					return false;
				DataObject other = (DataObject) obj;
				return Objects.equals(code, other.code);
			}

			@Override
			public int hashCode() {
				return Objects.hash(code);
			}
		}

	}

}
