/**
 *
 */
package com.sunsheen.mom.generate.service;

import java.util.Collection;

import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;

/**
 * @author zhengfan
 * @date 2025年4月15日
 */
public interface DataModelService {
	Restful<?> find(String projectName);

	Restful<?> create(DataModelDto dataModelDto);

	Restful<?> update(DataModelDto dataModelDto);

	Restful<?> delete(String projectName, String code);
	
	Restful<?> delete(String projectName, Collection<String> codes);
	
	/**
	 * 从后端已有dm中获取
	 * @param projectName
	 * @return
	 */
	Restful<?> init(String projectName);

	/**
	 * @param projectName
	 * @param code
	 * @return
	 */
	Restful<?> get(String projectName, String code);

	/**
	 * 上传DM文件
	 * @param projectName
	 * @param file
	 * @return
	 */
	Restful<?> upload(String projectName, MultipartFile file, String code);

	/**
	 * 搜索模型
	 * @param projectName
	 * @param keyword
	 * @return
	 */
    Restful<?> search(String projectName, String keyword);

	/**
	 * @param projectName
	 * @param code
	 * @param unitCode
	 * @return
	 */
	Restful<?> updateUnit(String projectName, String code, String unitCode);
}
