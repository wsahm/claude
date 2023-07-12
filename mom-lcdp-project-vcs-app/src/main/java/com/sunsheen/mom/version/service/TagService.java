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
	 * @param account
	 * @param repository
	 * @param tagName
	 * @param commitId
	 * @param tagMessage
	 * @return
	 */
	Restful createRelease(String account, String repository, String tagName, String commitId, String tagMessage);

	/**
	 * 查看版本列表即tag列表
	 * 
	 * @param account
	 * @param repository
	 * @param tagName
	 * @return
	 */
	Restful getReleaseList(String account, String repository, String tagName);

	/**
	 * 删除版本
	 * 
	 * @param account
	 * @param repository
	 * @param tagName
	 * @return
	 */
	Restful deleteRelease(String account, String repository, String tagName);

	/**
	 * 导出增量包
	 * 
	 * @param account
	 * @param repository
	 * @param name
	 * @param oldCommit
	 * @param newCommit
	 * @return
	 */
	Restful exportIncrementalPackage(String account, String repository, String name, String oldCommit,
			String newCommit);

}
