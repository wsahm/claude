/**
 *
 */
package com.sunsheen.mom.common.pojo.metadata;

import java.util.List;
import java.util.Map;
import java.util.Objects;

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
		 * 服务装配图数据
		 */
		private Map<String, Object> flow;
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

}
