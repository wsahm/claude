package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryModelDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryProcessDto;

/**
 * 工厂模型服务
 * @author ws
 * @date 2024.11.28
 */
public interface FactoryModelService {
	Restful get(String projectName, String code);

	Restful create(AddDto addDto);

	Restful save(FactoryModelDto saveDto);

	Restful delete(String projectName, String code);

	Restful rename(String projectName, String code, String name);
}
