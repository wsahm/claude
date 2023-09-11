/**
 *
 */
package com.sunsheen.mom.version.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @Date 2023年7月12日
 * @Type TagService
 */
public interface TagService {
	/**
	 * 发布版本
	 * 
	 * @param repositoryName
	 * @param tagName
	 * @param commitId
	 * @param tagMessage
	 * @return
	 */
	Restful createRelease(String repositoryName, String tagName, String commitId, String tagMessage);

	/**
	 * 删除版本
	 *
	 * @param repositoryName
	 * @param tagName
	 * @return
	 */
	Restful deleteRelease(String repositoryName, String tagName);

	/**
	 * 查看版本列表即tag列表
	 *
	 * @param repositoryName
	 * @return
	 */
	Restful getReleaseList(String repositoryName);

}
