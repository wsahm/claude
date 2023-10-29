package com.sunsheen.mom.generate.pojo.dto.structure.diagram;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StructureNodeDetailDto {
	private String projectName;
	
	private String meterialCode;
	
	private String fullPath;

	private String type;
}
