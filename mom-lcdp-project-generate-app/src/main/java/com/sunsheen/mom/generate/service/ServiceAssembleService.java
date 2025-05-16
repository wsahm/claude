package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.ServiceAssembleDto;

/**
 * 
 * @author zhengfan
 * @date 2025年5月16日
 */
public interface ServiceAssembleService {

	Restful get(String projectName, String code);

	Restful create(AddDto addDto);

	Restful save(ServiceAssembleDto saveDto);

	Restful delete(String projectName, String code);

	Restful rename(String projectName, String code, String name);
}
