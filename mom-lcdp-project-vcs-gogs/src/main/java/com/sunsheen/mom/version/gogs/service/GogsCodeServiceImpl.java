package com.sunsheen.mom.version.gogs.service;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.MergeResult;
import org.eclipse.jgit.api.MergeResult.MergeStatus;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.eclipse.jgit.transport.RemoteRefUpdate.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;
import com.sunsheen.mom.version.gogs.core.RedisUtil;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author zhengfan
 * @Date 2023年5月
 * @Type GogsCodeServiceImpl
 */
@Service
@Slf4j
public class GogsCodeServiceImpl implements RepositoryCodeService {
	private final String username;
	private final String password;
	private final GogsProperties gogs;

	@Autowired
	private RedisTemplate<String, Object> redisTemplate;

	public GogsCodeServiceImpl(GogsProperties gogs) {
		this.gogs = gogs;
		this.username = gogs.getUsername();
		this.password = gogs.getPassword();
	}

	@Override
	public Restful pull(String account, String repository) {
		try (Git git = GitUtil.getGit(gogs.getBaseLocalPath() + account + File.separator + repository,
				MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository), username, password)) {
			PullResult result = GitUtil.pull(git);
			if (result.isSuccessful()) {
				return Restful.builder().code(Restful.CODE_OK).msg("操作成功").build();
			} else {
				// 冲突文件列表
				MergeResult mergeResult = result.getMergeResult();
				if (mergeResult.getMergeStatus() == MergeStatus.CONFLICTING) {
					List<String> conflictFiles = GitUtil.getConflictFiles(git);
					// 将其持久化，redis、数据库等。在add/commit时删除
					//redisTemplate.opsForList().leftPushAll(GogsConstants.CONFLICT_KEY_REDIS + account, conflictFiles);
					RedisUtil.pushAll(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + account, conflictFiles);
					StringBuilder conflictDetails = new StringBuilder();
					for (String conflictPath : conflictFiles) {
						// 返回冲突详情
						List<DiffEntry> diffEntries = GitUtil.diffHead(git, conflictPath);

						for (DiffEntry diffEntry : diffEntries) {
							conflictDetails.append(GitUtil.convertDiffEntry(git, diffEntry)).append("\n");
						}
					}

					return Restful.builder().code(Restful.CODE_ERROR).msg("操作失败，文件冲突").data(conflictDetails).build();
				}

			}
			return Restful.builder().code(Restful.CODE_ERROR).msg("操作失败").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_OK).msg("操作失败，发生异常" + e.getMessage()).build();
		}

	}

	@Override
	public Restful push(String account, String repository, String commitMsg) {
		try (Git git = GitUtil.getGit(gogs.getBaseLocalPath() + account + File.separator + repository,
				MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository), username, password)) {
			GitUtil.add(git);
			GitUtil.commit(git, commitMsg);

			RedisUtil.removeKey(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + account);
			Iterable<PushResult> pushResults = GitUtil.push(git, username, password);
			for (PushResult pushResult : pushResults) {
				Collection<RemoteRefUpdate> pushRemoteRefUpdates = pushResult.getRemoteUpdates();
				for (RemoteRefUpdate pushRemoteRefUpdate : pushRemoteRefUpdates) {
					if (pushRemoteRefUpdate.getStatus() != Status.OK) {
						return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败").build();
					}
				}
			}

		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败，发生异常").build();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("推送成功").build();
	}

	@Override
	public Restful getConfilict(String account, String repository) {
		try (Git git = GitUtil.getGit(gogs.getBaseLocalPath() + account + File.separator + repository,
				MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository), username, password)) {
			List<String> conflictFiles = GitUtil.getConflictFiles(git);
			String redisKey = GogsConstants.CONFLICT_KEY_REDIS + account;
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
			StringBuilder conflictDetails = new StringBuilder();
			for (Object conflictPath : redisConflictList) {
				// 获取工作区与暂存区区别
				List<DiffEntry> diffEntries = GitUtil.diff(git, false, conflictPath.toString());
				for (DiffEntry diffEntry : diffEntries) {
					conflictDetails.append(GitUtil.convertDiffEntry(git, diffEntry)).append("\n");
				}
			}
			return Restful.builder().code(Restful.CODE_OK).data(conflictDetails.toString()).msg("获取冲突内容成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("获取冲突信息失败，发生异常").build();
		}
	}

	/**
	 * 组装储存地址
	 * 
	 * @param basePath      基地址，配置文件获取
	 * @param account       用户名
	 * @param repositoryUrl 仓库地址
	 * @deprecated(现路径上未加用户名，同时，仓库地址现可直接用仓库名) @return
	 */
	@SuppressWarnings("unused")
	@Deprecated
	private String getLocalPath(String basePath, String account, String repositoryUrl) {
		int index = repositoryUrl.lastIndexOf("/");

		String repositoryName = index != -1 ? repositoryUrl.substring(index + 1) : "";
		return basePath + File.separator + account + File.separator + repositoryName;

	}

}
