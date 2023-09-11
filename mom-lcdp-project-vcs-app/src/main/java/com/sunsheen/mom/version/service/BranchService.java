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
     * @return
     */
    Restful createRemoteBranch(String projectPath, String repositoryName, String localBranch, String branchName);

    /**
     * 删除远程分支
     *
     * @return
     */
    Restful deleteRemoteBranch(String projectPath, String repository, String branchName);

    /**
     * 获取远程分支列表
     *
     * @return
     */
    Restful getRemoteBranchList(String repository);

    /**
     * 获取提交历史
     *
     * @return
     */
    Restful getCommitHistory(String projectPath, String repository, String branch);

    /**
     * 远程分支回滚
     *
     * @return
     */
    Restful rollBackRemoteBranch(String projectPath, String repository, String branch, String commitId);

    /**
     * 冲突结局
     *
     * @return
     */
    Restful conflictSolveAuto(String projectPath, String repository, String branch);
}