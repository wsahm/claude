package com.sunsheen.mom.version.service.impl;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;

import org.eclipse.jgit.diff.DiffEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.core.RedisUtil;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;
import com.sunsheen.mom.version.properties.ProjectProperties;
import com.sunsheen.mom.version.service.CodeService;

import cn.hutool.core.collection.CollUtil;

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

    private final ProjectProperties projectProperties;

    public CodeServiceImpl(RepositoryCodeService repositoryCodeService, ProjectProperties projectProperties) {
        this.repositoryCodeService = repositoryCodeService;
        this.projectProperties = projectProperties;
    }

    @Override
    public Restful pull(String repository) {
        File project = Paths.get(projectProperties.getRootPath(), repository).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String projectPath = project.getAbsolutePath();
        Restful<List<String>> restful = repositoryCodeService.pull(projectPath, repository);
        if (restful.getCode() == Restful.CODE_ERROR) {
            List<String> conflictFiles = restful.getData();
            // 将其持久化，redis、数据库等。在add/commit时删除
            RedisUtil.pushAll(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + repository, conflictFiles);
            StringBuilder conflictDetails = new StringBuilder();
            for (String conflictPath : conflictFiles) {
                Restful<List<DiffEntry>> r1 = repositoryCodeService.diffHead(projectPath, repository, conflictPath);
                for (DiffEntry diffEntry : r1.getData()) {
                    Restful<String> r2 = repositoryCodeService.convertDiffEntry(projectPath, repository, diffEntry);
                    conflictDetails.append(r2.getData()).append("\n");
                }
            }
            return Restful.builder().code(Restful.CODE_ERROR).data(conflictDetails.toString()).build();
        }
        return restful;
    }

    @Override
    public Restful push(String repository, String commitMsg) {
        File project = Paths.get(projectProperties.getRootPath(), repository).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String projectPath = project.getAbsolutePath();
        RedisUtil.removeKey(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + repository);
        return repositoryCodeService.push(projectPath, repository, commitMsg);
    }

    @Override
    public Restful clone(String repository, boolean isForce) {
        File project = Paths.get(projectProperties.getRootPath(), repository).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        return repositoryCodeService.clone(projectProperties.getRootPath(), repository, isForce);
    }

    @Override
    public Restful getConfilict(String repository) {
        File project = Paths.get(projectProperties.getRootPath(), repository).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String projectPath = project.getAbsolutePath();

        Restful<List<String>> r1 = repositoryCodeService.getConflictFiles(projectPath, repository);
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
        return repositoryCodeService.getConflictInfo(projectPath, repository, redisConflictList);

    }
}
