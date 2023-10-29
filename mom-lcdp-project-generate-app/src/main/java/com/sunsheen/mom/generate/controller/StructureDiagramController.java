/**
 *
 */
package com.sunsheen.mom.generate.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.structure.diagram.StructureNodeDetailDto;
import com.sunsheen.mom.generate.service.StructureDiagramService;

/**
 * @author zhengfan
 * @date 2023年10月27日
 */
@RestController
@RequestMapping("/diagram")
public class StructureDiagramController {

	private final StructureDiagramService structureDiagramService;

	public StructureDiagramController(StructureDiagramService structureDiagramService) {
		this.structureDiagramService = structureDiagramService;
	}

	@GetMapping("/view")
	public Restful viewProject(@RequestBody StructureNodeDetailDto structureNodeDetailDto) {
		return structureDiagramService.getStructureDiagramById(structureNodeDetailDto);
	}
}
