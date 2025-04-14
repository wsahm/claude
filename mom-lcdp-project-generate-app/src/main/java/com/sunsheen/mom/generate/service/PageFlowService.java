package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageFlowDto;

public interface PageFlowService {

    Restful get(String projectName, String code);

    Restful create(AddDto addDto);

    Restful save(PageFlowDto pageFlowDto);

    Restful delete(String projectName, String code);

    Restful copy(PageFlowDto pageFlowDto);

    Restful rename(String projectName, String code, String name);

	/**
	 * @param projectName
	 * @return
	 */
	Restful find(String projectName);
}
