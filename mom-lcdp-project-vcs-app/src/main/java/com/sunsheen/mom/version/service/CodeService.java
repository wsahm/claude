package com.sunsheen.mom.version.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type CodeService
 */
public interface CodeService {
	/**
	 * 拉取
	 * 
	 * @param repository
	 * @return
	 */
	Restful pull(String repository);

	/**
	 * 推送
	 *
	 * @param repository
	 * @param commitMsg
	 * @return
	 */
	Restful push(String repository, String commitMsg);

	/**
	 * 克隆
	 *
	 * @param repository
	 * @param isForce
	 * @return
	 */
	Restful clone(String repository, boolean isForce);

	/**
	 * 查看冲突详情
	 * 
	 * @param repository
	 * @return
	 */
	Restful getConfilict(String repository);

}
