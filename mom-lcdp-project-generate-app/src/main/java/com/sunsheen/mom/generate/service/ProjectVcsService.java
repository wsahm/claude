package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.VcsUrlDto;
import com.sunsheen.mom.version.common.pojo.BranchListDto;

import java.util.List;

public interface ProjectVcsService {
    /**
     * 获取项目当前分支
     * @param projectName
     * @param type 1前端，2后端
     * @return
     */
    Restful<String> getBranch(String projectName, String type);

    /**
     * 获取项目所有分支
     * @param projectName
     * @param type
     * @return
     */
    Restful<List<BranchListDto>> getAllBranch(String projectName, String type);

    /**
     * 创建分支
     * @param projectName
     * @param type
     * @param branchName
     */
    void createBranch(String projectName, String type, String branchName);

    /**
     * 删除分支
     * @param projectName
     * @param type
     * @param branchName
     */
    void deleteBranch(String projectName, String type, String branchName);

    /**
     * 推送
     * @param projectName
     * @param type
     */
    void push(String projectName, String type, String commitMsg);

    /**
     * 拉取
     * @param projectName
     * @param type
     */
    void pull(String projectName, String type);

    /**
     * 提交
     * @param projectName
     * @param type
     * @param commitMsg
     */
    void commit(String projectName, String type, String commitMsg);

    /**
     * 切换分支
     * @param projectName
     * @param type
     * @param branchName
     */
    void switchBranch(String projectName, String type, String branchName);

    /**
     * 获取项目前后端仓库地址
     * @param projectName
     * @return
     */
    Restful<VcsUrlDto> getVcsUrl(String projectName);
}
