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
	 * @param account
	 * @param branchName
	 * @param repository
	 * @return
	 */
	default Restful delete(String account, String branchName, String repository) {
		return null;
	}

	/**
	 * 创建远程分支
	 * 
	 * @param account
	 * @param localBranch 本地分支名
	 * @param branchName
	 * @param repository
	 * @return
	 */
	default Restful create(String account, String localBranch, String branchName, String repository) {
		return null;
	}

	/**
	 * 合并分支
	 * 
	 * @param account
	 * @param repository
	 * @param sourceBranch
	 * @param targetSourceBranch
	 * @return
	 */
	default Restful mergeRemoteBranch(String account, String repository, String sourceBranch,
			String targetSourceBranch) {
		return null;
	}

	/**
	 * 回滚本地分支
	 * 
	 * @param account
	 * @param repository
	 * @param branch
	 * @param commitId
	 * @return
	 */
	default Restful rollBackLocalBranch(String account, String repository, String branch, String commitId) {
		return null;
	}

	/**
	 * 回滚远程分支，保留提交历史，撤销指定提交
	 * 
	 * @param account
	 * @param repository 仓库名
	 * @param branch     分支名
	 * @param commitId   提交id
	 * @return
	 */
	default Restful rollBackRemoteBranch(String account, String repository, String branch, String commitId) {
		return null;
	}

	/**
	 * 冲突解决，自动解决方式（回滚本地至远程最新提交，放弃本地所有更改，慎用）
	 * 
	 * @param account
	 * @param repository
	 * @param branch
	 * @return
	 */
	default Restful conflictSolveAuto(String account, String repository, String branch) {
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
	 * 
	 * @param account
	 * @param repository
	 * @param branch
	 * @return
	 */
	default Restful getCommitList(String account, String repository, String branch) {
		return null;
	}
}
