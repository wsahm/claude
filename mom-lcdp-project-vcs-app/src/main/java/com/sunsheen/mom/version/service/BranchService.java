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
    Restful createRemoteBranch(String account, String localBranch, String branchName, String repository);

    /**
     * 删除远程分支
     *
     * @return
     */
    Restful deleteRemoteBranch(String account, String branchName, String repository);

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
    Restful getCommitHistory(String account, String repository, String branch);

    /**
     * 远程分支回滚
     *
     * @return
     */
    Restful rollBackRemoteBranch(String account, String repository, String branch, String commitId);

    /**
     * 冲突结局
     *
     * @return
     */
    Restful conflictSolveAuto(String account, String repository, String branch);
}