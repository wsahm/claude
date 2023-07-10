package com.sunsheen.mom.version.service;

import com.sunsheen.mom.common.pojo.Restful;
/**
 * 
 * @author zhengfan
 * @Date 2023年7月7日
 * @Type BranchService
 */
public interface BranchService {
	/**
	 * 删除远程分支
	 * 
	 * @param account
	 * @param branchName
	 * @param repository
	 * @return
	 */
	Restful deleteRemoteBranch(String account, String branchName, String repository);
	/**
	 * 获取远程分支列表
	 * @param repository
	 * @return
	 */
	Restful getRemoteBranchList(String repository);
}
