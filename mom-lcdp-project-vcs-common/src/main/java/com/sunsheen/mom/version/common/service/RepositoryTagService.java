/**
 * 
 */
package com.sunsheen.mom.version.common.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @Date 2023年7月12日
 * @Type RepositoryTagService
 */
public interface RepositoryTagService {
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
	default Restful createRelease(String account, String repository, String tagName, String commitId,
			String tagMessage) {
		return null;
	}

	/**
	 * 查看版本列表即tag列表
	 * 
	 * @param account
	 * @param repository
	 * @param tagName
	 * @return
	 */
	default Restful getReleaseList(String account, String repository, String tagName) {
		return null;
	}

	/**
	 * 删除版本
	 * 
	 * @param account
	 * @param repository
	 * @param tagName
	 * @return
	 */
	default Restful deleteRelease(String account, String repository, String tagName) {
		return null;
	}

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
	default Restful exportIncrementalPackage(String account, String repository, String name, String oldCommit,
			String newCommit) {
		return null;
	}
}
