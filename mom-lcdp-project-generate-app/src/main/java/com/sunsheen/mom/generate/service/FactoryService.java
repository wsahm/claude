/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;

/**
 * @author zhengfan
 * @date 2025年5月29日
 */
public interface FactoryService {
	
	Restful<?> create(AddDto addDto);

	/**
	 * @param projectName
	 * @param code
	 * @param name
	 * @return
	 */
	Restful rename(String projectName, String code, String name);

}
