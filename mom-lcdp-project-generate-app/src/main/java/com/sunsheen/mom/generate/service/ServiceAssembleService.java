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

	/**
	 * 发布单个服务装配
	 * @param projectName
	 * @param code
	 * @return
	 */
	Restful push(String projectName, String code);

	/**
	 * 保存并发布服务装配
	 * @param serviceAssembleDto
	 * @return
	 */
	Restful saveAndPush(ServiceAssembleDto serviceAssembleDto);

	/**
	 * 获取工程下的服务构件
	 * @param projectName
	 * @return
	 */
	Restful componentList(String projectName);

	/**
	 * 服务装配仿真打包
	 * @param projectName
	 * @return
	 */
    Restful packageAssemble(String projectName);
}
