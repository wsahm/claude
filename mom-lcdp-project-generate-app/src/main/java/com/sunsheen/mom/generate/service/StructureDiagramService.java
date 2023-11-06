/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureDiagramDto;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureNodeDetailDto;

/**
 * @author zhengfan
 * @date 2023年10月27日
 */
public interface StructureDiagramService {
	/**
	 * 获取工程结构图数据
	 * 
	 * @param structureNodeDetailDto
	 * @return
	 */
	Restful<StructureDiagramDto> getStructureDiagramDataByNode(StructureNodeDetailDto structureNodeDetailDto);
}
