package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;

public interface PmService {

    Restful createDefinition(DefinitionDto definitionDto);

	/**
	 * @param typeId
	 * @return
	 */
	Restful findDefinitionByType(String typeId);

	/**
	 * @param projectName
	 * @param unitCode
	 * @return
	 */
	Restful findDefinition(String projectName, String unitCode);
}
