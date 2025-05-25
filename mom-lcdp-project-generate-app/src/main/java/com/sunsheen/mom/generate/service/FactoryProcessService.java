package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryProcessDto;

/**
 * 
 * @author zhengfan
 * @date 2025年5月25日
 */
public interface FactoryProcessService {

	Restful get(String projectName, String code);

	Restful create(AddDto addDto);

	Restful save(FactoryProcessDto saveDto);

	Restful delete(String projectName, String code);

	Restful rename(String projectName, String code, String name);
}
