package com.sunsheen.mom.version.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @Date 2023年7月7日
 * @Type BranchService
 */
public interface BranchService {
	/**
	 * 创建远程分支
	 * 
	 * @param repositoryName
	 * @param localBranch
	 * @param remoteBranch
	 * @return
	 */
	Restful createRemoteBranch(String repositoryName, String localBranch, String remoteBranch);

	/**
	 * 删除远程分支
	 * 
	 * @param repositoryName
	 * @param branchName
	 * @return
	 */
	Restful deleteRemoteBranch(String repositoryName, String branchName);

	/**
	 * 获取远程分支列表
	 * 
	 * @param repositoryName
	 * @return
	 */
	Restful getRemoteBranchList(String repositoryName);

	/**
	 * 获取提交历史
	 * 
	 * @param repositoryName
	 * @param branch
	 * @return
	 */
	Restful getCommitHistory(String repositoryName, String branch);

	/**
	 * 远程分支回滚
	 * 
	 * @param repositoryName
	 * @param branch
	 * @param commitId
	 * @return
	 */
	Restful rollBackRemoteBranch(String repositoryName, String branch, String commitId);

	/**
	 * 冲突解决
	 * 
	 * @param repositoryName
	 * @param branch
	 * @return
	 */
	Restful conflictSolveAuto(String repositoryName, String branch);
}