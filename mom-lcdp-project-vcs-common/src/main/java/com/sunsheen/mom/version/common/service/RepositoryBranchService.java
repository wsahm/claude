/**
 *
 */
package com.sunsheen.mom.version.common.service;

import java.util.List;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.BranchListDto;
import com.sunsheen.mom.version.common.pojo.Commit;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type RepositoryBranchService
 */
public interface RepositoryBranchService {
	/**
	 * 创建远程分支
	 *
	 * @return
	 */
	default Restful create(String projectPath, String repositoryName, String localBranch, String remoteBranch) {
		return null;
	}

    /**
     * 创建本地分支
     * @param projectPath
     * @param repositoryName
     * @param branchName
     * @return
     */
    default Restful<?> createLocal(String projectPath, String repositoryName, String branchName) {
        return null;
    }

	/**
	 * 删除远程分支
	 *
	 * @return
	 */
	default Restful delete(String projectPath, String repositoryName, String branchName) {
		return null;
	}

    /**
     * 删除本地分支
     * @param projectPath
     * @param repositoryName
     * @param branchName
     * @return
     */
    default Restful<?> deleteLocal(String projectPath, String repositoryName, String branchName) {
        return null;
    }

	/**
	 * 分支列表
	 *
	 * @param repository
	 * @deprecated
	 * @return
	 */
	default Restful getBranchList(String repository) {
		return null;
	}

	/**
	 * 分支列表
	 * 
	 * @param projectPath
	 * @param repositoryName
	 * @return
	 */
	default Restful<List<BranchListDto>> getBranchList(String projectPath, String repositoryName) {
		return null;
	}

	/**
	 * 当前分支指向提交
	 * 
	 * @param projectPath
	 * @param repositoryName
	 * @param branchName
	 * @return
	 */
	default Restful<String> getBranchCommitId(String projectPath, String repositoryName, String branchName) {
		return null;
	}

	/**
	 * 合并分支
	 * 
	 * @param projectPath        应该是临时目录
	 * @param repository
	 * @param sourceBranch
	 * @param targetSourceBranch
	 * @return
	 */
	default Restful mergeRemoteBranch(String projectPath, String repository, String sourceBranch,
			String targetSourceBranch) {
		return null;
	}

	/**
	 * 回滚本地分支
	 *
	 * @return
	 */
	default Restful rollBackLocalBranch(String projectPath, String repository, String commitId) {
		return null;
	}

	/**
	 * 回滚远程分支，保留提交历史，撤销指定提交
	 *
	 * @return
	 */
	default Restful rollBackRemoteBranch(String projectPath, String repository, String branch, String commitId) {
		return null;
	}

	default Restful revertLocalBranch(String projectPath, String repositoryName, String branch, String commitId) {
		return null;
	}

	/**
	 * 冲突解决，自动解决方式（回滚本地至远程最新提交，放弃本地所有更改，慎用）
	 *
	 * @return
	 */
	default Restful conflictSolveAuto(String projectPath, String repository, String branch) {
		return null;
	}

	/**
	 * 获取分支提交列表
	 *
	 * @return
	 */
	default Restful<List<Commit>> getCommitList(String projectPath, String repository, String branch) {
		return null;
	}

    /**
     * 切换分支
     * @param projectPath
     * @param repositoryName
     * @return
     */
    default Restful<?> switchBranch(String projectPath, String repositoryName, String branchName) {
        return null;
    }
}
