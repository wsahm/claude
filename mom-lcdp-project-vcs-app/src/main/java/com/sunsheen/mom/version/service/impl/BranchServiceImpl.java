package com.sunsheen.mom.version.service.impl;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.core.RedisUtil;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;
import com.sunsheen.mom.version.properties.ProjectProperties;
import com.sunsheen.mom.version.service.BranchService;

import cn.hutool.core.collection.CollUtil;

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

	private final ProjectProperties projectProperties;

	public BranchServiceImpl(ProjectProperties projectProperties) {
		this.projectProperties = projectProperties;
	}

	@Override
	public Restful createRemoteBranch(String repositoryName, String localBranch, String branchName) {
		File project = Paths.get(projectProperties.getRootPath(), repositoryName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
		}
		String projectPath = project.getAbsolutePath();
		return repositoryBranchService.create(projectPath, repositoryName, localBranch, branchName);
	}

	@Override
	public Restful deleteRemoteBranch(String repositoryName, String branchName) {
		File project = Paths.get(projectProperties.getRootPath(), repositoryName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
		}
		String projectPath = project.getAbsolutePath();
		return repositoryBranchService.delete(projectPath, repositoryName, branchName);
	}

	@Override
	public Restful getRemoteBranchList(String repository) {

		return repositoryBranchService.getBranchList(repository);
	}

	@Override
	public Restful getCommitHistory(String repositoryName, String branch) {
		File project = Paths.get(projectProperties.getRootPath(), repositoryName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
		}
		String projectPath = project.getAbsolutePath();
		return repositoryBranchService.getCommitList(projectPath, repositoryName, branch);
	}

	@Override
	public Restful rollBackRemoteBranch(String repositoryName, String branch, String commitId) {
		File project = Paths.get(projectProperties.getRootPath(), repositoryName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
		}
		String projectPath = project.getAbsolutePath();
		Restful r1 = repositoryBranchService.revertLocalBranch(projectPath, repositoryName, branch, commitId);
		if (r1.getCode() == Restful.CODE_ERROR) {
			Restful<List<String>> r2 = repositoryCodeService.getConflictFiles(projectPath, repositoryName);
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
			return repositoryCodeService.getConflictInfo(projectPath, repositoryName, redisConflictList);
		}
		return repositoryCodeService.push(projectPath, repositoryName, "回滚远程分支");
	}

	@Override
	public Restful conflictSolveAuto(String repositoryName, String branch) {
		File project = Paths.get(projectProperties.getRootPath(), repositoryName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
		}
		String projectPath = project.getAbsolutePath();
		Restful restful = repositoryBranchService.conflictSolveAuto(projectPath, repositoryName, branch);
		if (restful.getCode() == Restful.CODE_OK) {
			RedisUtil.removeKey(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + repositoryName);
		}
		return restful;
	}

}
