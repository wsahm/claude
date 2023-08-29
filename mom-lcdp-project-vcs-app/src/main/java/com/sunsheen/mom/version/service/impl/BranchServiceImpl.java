package com.sunsheen.mom.version.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;
import com.sunsheen.mom.version.core.RedisUtil;
import org.eclipse.jgit.revwalk.RevCommit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.service.BranchService;

import java.util.List;

/**
 * @author zhengfan
 * @Date 2023年7月7日
 * @Type BranchServiceImpl
 */
@Service
public class BranchServiceImpl implements BranchService {


    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RepositoryBranchService repositoryBranchService;

    @Autowired
    private RepositoryCodeService repositoryCodeService;

    @Override
    public Restful createRemoteBranch(String account, String localBranch, String branchName, String repository) {
        return repositoryBranchService.create(account, localBranch, branchName, repository);
    }

    @Override
    public Restful deleteRemoteBranch(String account, String branchName, String repository) {
        return repositoryBranchService.delete(account, branchName, repository);
    }

    @Override
    public Restful getRemoteBranchList(String repository) {
        return repositoryBranchService.getBranchList(repository);
    }

    @Override
    public Restful getCommitHistory(String account, String repository, String branch) {
        return repositoryBranchService.getCommitList(account, repository, branch);
    }

    @Override
    public Restful rollBackRemoteBranch(String account, String repositoryName, String branch, String commitId) {
        Restful<RevCommit> r1 = repositoryBranchService.revertLocalBranch("", repositoryName, branch, commitId);
        if (r1.getData() == null) {
            Restful<List<String>> r2 = repositoryCodeService.getConflictFiles("", repositoryName);
            List<String> confictList = r2.getData();
            String redisKey = GogsConstants.CONFLICT_KEY_REDIS + repositoryName;
            List<Object> redisConflictList = RedisUtil.getListAll(redisTemplate, redisKey);
            if (CollUtil.isEmpty(confictList) && CollUtil.isEmpty(redisConflictList)) {
                return Restful.builder().code(Restful.CODE_ERROR).msg("回滚失败，发生未知错误").build();
            }
            if (CollUtil.isNotEmpty(confictList)) {
                // 移除redis中
                RedisUtil.removeKey(redisTemplate, redisKey);
                RedisUtil.pushAll(redisTemplate, redisKey, confictList);
            }
            redisConflictList = RedisUtil.getListAll(redisTemplate, redisKey);
            return repositoryCodeService.getConflictInfo("", repositoryName, redisConflictList);
        }
        return null;
    }

    @Override
    public Restful conflictSolveAuto(String account, String repository, String branch) {
        Restful restful = repositoryBranchService.conflictSolveAuto(account, repository, branch);
        if (restful.getCode() == Restful.CODE_OK) {
            RedisUtil.removeKey(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + repository);
        }
        return restful;
    }


}
