package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.generate.pojo.dto.project.FactoryModelDto;

/**
 * @author wanfulin
 * @date 2024.11.28
 */
public interface FactoryModelService {


	void add(FactoryModelDto factoryModelDto);

	String find(String key);

	void delete(String key);
}
