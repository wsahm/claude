package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryModelDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 工厂模型服务
 * @author ws
 * @date 2024.11.28
 */
public interface FactoryModelService {
	Restful get(String projectName, String code);

	Restful create(AddDto addDto);

	Restful save(FactoryModelDto saveDto, MultipartFile file) throws IOException;

	Restful delete(String projectName, String code);

	Restful rename(String projectName, String code, String name);

	/**
	 * 获取工厂模型内容
	 * @param projectName
	 * @param code
	 * @return
	 */
	String getContent(String projectName, String code);

	/**
	 * 获取工厂模型内容文件
	 * @param projectName
	 * @param code
	 */
	File getContentFile(String projectName, String code);

	/**
	 * 获取全部工厂模型信息
	 * @param projectName
	 * @return
	 */
	Restful list(String projectName);

    Restful save(FactoryModelDto saveDto);
}
