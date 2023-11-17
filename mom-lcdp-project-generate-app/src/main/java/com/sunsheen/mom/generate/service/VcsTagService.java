/**
 * 
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.ManagerNodeCreateDto;
import com.sunsheen.mom.version.common.pojo.ProjectReleaseDto;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsTagService
 */
public interface VcsTagService {

	/**
	 * 版本列表
	 * 
	 * @param projectName
	 * @return
	 */
	Restful getTagList(String projectName);

	/**
	 * 增加
	 * 
	 * @param projectName
	 * @param projectReleaseDto
	 * @return
	 */
	Restful add(String projectName, ProjectReleaseDto projectReleaseDto);

	/**
	 * 删除
	 * 
	 * @param projectName
	 * @param tagName
	 * @return
	 */
	Restful delete(String projectName, String tagName);

	/**
	 * @param token
	 * @param refreshToken
	 * @return
	 */
	Restful getManagerNodes(String token, String refreshToken);

	/**
	 * @param managerNodeCreateDto
	 * @param token
	 * @param refreshToken
	 * @return
	 */
	Restful addManagerNode(ManagerNodeCreateDto managerNodeCreateDto, String token, String refreshToken);

	/**
	 * @param file
	 * @return
	 */
	Restful deploy(String appId, String tagId);
	
	/**
	 * 获取部署包列表
	 * 
	 * @param projectName
	 * @return
	 */
	Restful getDeployPackage(String projectName);

	/**
	 * 删除部署包
	 * 
	 * @param appId
	 * @return
	 */
	Restful deleteDeployPackage(String appId);

	/**
	 * @param appId
	 * @param id
	 * @param fileName
	 * @return
	 */
	Restful deploy(String appId, String id, String fileName);

}
