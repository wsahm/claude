/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.structure.diagram;

import java.util.List;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2023年10月27日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StructureDiagramDto {
	
	private StructureNodeDto front;
	
	private StructureNodeDto current;

	private StructureDiagram sibling;
	
	private StructureDiagram behind;
	
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class StructureDiagram {
		private List<StructureNodeDto> nodes;
		
		private Set<StructureLineDto> edges;
	}
}
