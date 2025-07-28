/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author wensong
 * @date 2025年4月22日
 */
public interface DataModelJsonService {
	Restful<?> find(String projectName);

	Restful<?> update(DataModelDto dataModelDto);

	Restful<?> delete(String projectName, String code);

	/**
	 * 根据父级code删除
	 * @param projectName
	 * @param parentCode
	 * @return
	 */
	Restful<?> deleteByParentCode(String projectName, String parentCode);
	/**
	 * @param projectName
	 * @param code
	 * @return
	 */
	Restful<?> get(String projectName, String code);

	/**
	 * 上传json文件
	 *
	 * @param projectName
	 * @param parentCode
	 * @param file
	 * @return
	 */
	Restful<?> upload(String projectName, String parentCode, MultipartFile file);

	/**
	 * 搜索
	 * @param projectName
	 * @param keyword
	 * @return
	 */
	Restful<?> search(String projectName, String keyword);

	/**
	 * 根据DM的code获取json
	 * @param projectName
	 * @param dmCode
	 * @return
	 */
	Restful<?> getByDmCode(String projectName, String dmCode);

	/**
	 * 上传数据模型结构到基础资源库
	 * @param projectName
	 * @param code
	 * @return
	 */
    Restful uploadToResource(String projectName, String code);

	/**
	 * 查询资源库中的数据模型结构
	 * @return
	 */
	Restful<?> listBaseSource();

	/**
	 * 下载基础资源库中的数据模型
	 * @param projectName
	 * @param dataModelJsonId
	 * @param parentCode
	 * @return
	 */
	Restful<?> downloadBaseSource(String projectName, String dataModelJsonId, String parentCode);
}
