/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureDiagramDto;

/**
 * @author zhengfan
 * @date 2023年10月27日
 */
public interface StructureDiagramService {

	Restful<StructureDiagramDto> getStructureDiagramById(String projectName, String id);
}
