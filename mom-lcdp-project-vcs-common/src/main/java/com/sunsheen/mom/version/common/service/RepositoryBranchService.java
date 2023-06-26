/**
 * 
 */
package com.sunsheen.mom.version.common.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type RepositoryBranchService
 */
public interface RepositoryBranchService {
	/**
	 * 删除远程分支
	 * 
	 * @param branchName
	 * @return
	 */
	default Restful delete(String branchName, String repository) {
		return null;
	}

	/**
	 * 创建远程分支
	 * 
	 * @param localBranch 本地分支名
	 * @param branchName
	 * @param repository
	 * @return
	 */
	default Restful create(String branchName, String repository) {
		return null;
	}

	/**
	 * 创建远程分支
	 * 
	 * @param localBranch 本地分支名
	 * @param branchName
	 * @param repository
	 * @return
	 */
	default Restful create(String localBranch, String branchName, String repository) {
		return null;
	}

	/**
	 * 合并分支
	 * 
	 * @param repository
	 * @param sourceBranch
	 * @param targetSourceBranch
	 * @return
	 */
	default Restful mergeRemoteBranch(String repository, String sourceBranch, String targetSourceBranch) {
		return null;
	}
	/**
	 * 回滚本地分支
	 * @param repository
	 * @param branch
	 * @param commitId
	 * @return
	 */
	default Restful rollBackLocalBranch(String repository, String branch, String commitId) {
		return null;
	}
	/**
	 * 回滚远程分支
	 * @param repository
	 * @param branch
	 * @param commitId
	 * @return
	 */
	default Restful rollBackRemoteBranch(String repository, String branch, String commitId) {
		return null;
	}
	/**
	 * 冲突解决
	 * @param repository
	 * @param branch
	 * @return
	 */
	default Restful conflictSolve(String repository, String branch) {
		return null;
	}
	/**
	 * 分支列表
	 * 
	 * @param repository
	 * @return
	 */
	default Restful getBranchList(String repository) {
		return null;
	}
	/**
	 * 获取分支提交列表
	 * @param repository
	 * @param branch
	 * @return
	 */
	default Restful getCommitList(String repository, String branch) {
		return null;
	}
}
