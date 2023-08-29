package com.sunsheen.mom.version.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;
import com.sunsheen.mom.version.core.RedisUtil;
import com.sunsheen.mom.version.service.CodeService;
import org.eclipse.jgit.diff.DiffEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type CodeServiceImpl
 */
@Service
public class CodeServiceImpl implements CodeService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final RepositoryCodeService repositoryCodeService;

    public CodeServiceImpl(RepositoryCodeService repositoryCodeService) {
        this.repositoryCodeService = repositoryCodeService;
    }

    @Override
    public Restful pull(String projectPath, String repository) {
        // TODO: 2023/8/29  projectPath需要根据实际场景自动生成
        Restful<List<String>> restful = repositoryCodeService.pull("", repository);
        if (restful.getCode() == Restful.CODE_ERROR) {
            List<String> conflictFiles = restful.getData();
            // 将其持久化，redis、数据库等。在add/commit时删除
            RedisUtil.pushAll(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + repository, conflictFiles);
            StringBuilder conflictDetails = new StringBuilder();
            for (String conflictPath : conflictFiles) {
                Restful<List<DiffEntry>> r1 = repositoryCodeService.diffHead("", repository, conflictPath);
                for (DiffEntry diffEntry : r1.getData()) {
                    Restful<String> r2 = repositoryCodeService.convertDiffEntry("", repository, diffEntry);
                    conflictDetails.append(r2.getData()).append("\n");
                }
            }
            return Restful.builder().code(Restful.CODE_ERROR).data(conflictDetails.toString()).build();
        }
        return restful;
    }

    @Override
    public Restful push(String account, String repository, String commitMsg) {
        RedisUtil.removeKey(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + repository);
        return repositoryCodeService.push(account, repository, commitMsg);
    }


    @Override
    public Restful clone(String account, String repository, boolean isForce) {
        return repositoryCodeService.clone(account, repository, isForce);
    }

    @Override
    public Restful getConfilict(String account, String repository) {
        Restful<List<String>> r1 = repositoryCodeService.getConflictFiles("", repository);
        List<String> conflictFiles = r1.getData();
        String redisKey = GogsConstants.CONFLICT_KEY_REDIS + repository;
        List<Object> redisConflictList = RedisUtil.getListAll(redisTemplate, redisKey);
        if (CollUtil.isEmpty(conflictFiles) && CollUtil.isEmpty(redisConflictList)) {
            return Restful.builder().code(Restful.CODE_OK).msg("没有冲突内容").build();
        }
        if (CollUtil.isNotEmpty(conflictFiles)) {
            // 移除redis中
            RedisUtil.removeKey(redisTemplate, redisKey);
            RedisUtil.pushAll(redisTemplate, redisKey, conflictFiles);
        }
        redisConflictList = RedisUtil.getListAll(redisTemplate, redisKey);
        return repositoryCodeService.getConflictInfo("", repository, redisConflictList);


    }
}
