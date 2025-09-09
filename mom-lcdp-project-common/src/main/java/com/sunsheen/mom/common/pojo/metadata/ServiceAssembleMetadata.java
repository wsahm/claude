/**
 *
 */
package com.sunsheen.mom.common.pojo.metadata;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

/**
 * @author zhengfan
 * @date 2025年5月16日
 */
public class ServiceAssembleMetadata
		extends BaseMetadata<BaseMetadata.Meta, ServiceAssembleMetadata.Reference, ServiceAssembleMetadata.Source> {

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

		/**
		 * 来源
		 */
		private String original;

		/**
		 * 服务装配图数据
		 */
		private Flow flow;
		/**
		 * 生成的代码
		 */
		private String content;
		/**
		 * 所需的依赖，即图中拖出来的组件依赖
		 */
		private List<Maven> dependencies;
		
		/**
		 * 类名
		 */
		private String className;

		private String dispaly;

	}

	@Data
	public static class Maven {
		private String groupId;

		private String artifactId;

		private String version;

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			Maven other = (Maven) obj;
			return Objects.equals(artifactId, other.artifactId) && Objects.equals(groupId, other.groupId)
					&& Objects.equals(version, other.version);
		}

		@Override
		public int hashCode() {
			return Objects.hash(artifactId, groupId, version);
		}
		
		
	}

	@Data
	public static class Flow {
		private Object edges;
		private List<Node> nodes;
		private Object position;
		private Object viewport;
		private Double zoom;
	}

	@Data
	public static class Node {
		private String id;
		private Boolean initialized;
		private Object position;
		private String type;
		private Map<String, Object> data;
	}

	@Data
	public static class Param {
		private Long id;
		private String dataId;
		private String dataNodeId;
		private String handleColor;
		private String name;
		private String nodeId;
		private Boolean popoverVisible;
		private String type;
	}


	@Getter
	@AllArgsConstructor
	public enum NodeTypeEnum {
		/**
		 * 组件
		 */
		COMPONENT("component"),
		/**
		 * 参数
		 */
		PARAM("param"),
		/**
		 * 返回值
		 */
		RETURN("return");
		private String type;
	}

}
