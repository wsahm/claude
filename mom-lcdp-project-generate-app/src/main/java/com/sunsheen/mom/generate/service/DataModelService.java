/**
 *
 */
package com.sunsheen.mom.generate.service;

import java.util.Collection;
import java.util.List;

import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDataIdTreeDto;
import org.springframework.web.multipart.MultipartFile;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;

/**
 * @author zhengfan
 * @date 2025年4月15日
 */
public interface DataModelService {
	Restful<?> find(String projectName, String unitCode);

	Restful<?> create(DataModelDto dataModelDto);

	
	Restful<?> save(DataModelDto dataModelDto);
	
	Restful<?> saveAndPush(DataModelDto dataModelDto);
	
	Restful<?> delete(String projectName, String code, List<String> reference);
	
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
	 * @param unitCode
	 * @return
	 */
	Restful<?> findDataObject(String projectName, String unitCode);

	/**
	 * @param projectName
	 * @param code
	 * @param unitCode
	 * @return
	 */
	Restful<?> deleteRef(String projectName, String code, String unitCode);
	
	Restful<?> deleteRef(String projectName, Collection<String> codes, String unitCode);

	/**
	 * @param projectName
	 * @param code
	 * @return
	 */
	Restful<?> findReference(String projectName, String code);

	/**
	 * 增加数据模型与场景单元的引用关系
	 * @param projectName
	 * @param code 数据模型code
	 * @param unitCode 场景单元code
	 * @return
	 */
	Restful<?> addRef(String projectName, String code, String unitCode);


	/**
	 * 重命名数据模型
	 *
	 * @param projectName
	 * @param code
	 * @param name
	 * @param fileName
	 * @return
	 */
	Restful rename(String projectName, String code, String name, String fileName);

	/**
	 *
	 * 上传数据模型到基础资源库
	 * @param projectName
	 * @param code
	 * @return
	 */
	Restful uploadToResource(String projectName, String code);

	/**
	 * 查询资源库中的数据模型
	 * @return
	 */
	Restful<?> listBaseSource();

	/**
	 * 下载基础资源库中的数据模型
	 * @param projectName
	 * @param dataModelId
	 * @param parentCode
	 * @return
	 */
	Restful<?> downloadBaseSourceDataModel(String projectName, String dataModelId, String parentCode);

    /**
     * 获取工程中全部的数据模型的dataId
     * @param projectName
     * @return
     */
    Restful<List<DataModelDataIdTreeDto>> getAllDataId(String projectName);
}
