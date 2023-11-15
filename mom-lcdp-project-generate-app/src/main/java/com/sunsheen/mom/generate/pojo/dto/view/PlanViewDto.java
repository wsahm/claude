/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.view;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2023年11月15日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanViewDto extends ViewBaseDto{
	/**
	 * 父节点
	 */
	private StructureNodeDto front;
	/**
	 * 当前节点
	 */
	private StructureNodeDto current;
	/**
	 * 同级
	 */
	private StructureDiagram sibling;
	/**
	 * 子级
	 */
	private StructureDiagram behind;

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class StructureDiagram {
		private List<StructureNodeDto> nodes;
		
		private Set<StructureLineDto> edges;
	}
	
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class StructureNodeDto {
		private String id;
		
		private String label;
		
		private String fullPath;

		private String type;

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			StructureNodeDto other = (StructureNodeDto) obj;
			return Objects.equals(id, other.id);
		}

		@Override
		public int hashCode() {
			return Objects.hash(id);
		}
	}
	
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class StructureLineDto {
		
		private String id;
		
		private String source;
		
		private String target;

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			StructureLineDto other = (StructureLineDto) obj;
			return Objects.equals(source, other.source) && Objects.equals(target, other.target);
		}

		@Override
		public int hashCode() {
			return Objects.hash(source, target);
		}
	}
}
