/**
 * 
 */
package com.sunsheen.mom.version.gogs.service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;
import com.sunsheen.mom.version.gogs.core.RedisUtil;
import com.sunsheen.mom.version.gogs.pojo.CommitBo;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type GogsServiceImpl
 */
@Service
@Slf4j
public class GogsBranchServiceImpl implements RepositoryBranchService {

	private final String username;
	private final String password;
	private GogsProperties gogs;

	@Autowired
	private RedisTemplate<String, Object> redisTemplate;

	public GogsBranchServiceImpl(GogsProperties gogs) {
		this.gogs = gogs;
		this.username = gogs.getUsername();
		this.password = gogs.getPassword();
	}

	@Override
	public Restful create(String account, String localBranch, String branchName, String repository) {
		try (Git git = GitUtil.getGit(gogs.getBaseLocalPath() + account + File.separator + repository,
				MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository));) {
			Iterable<PushResult> pushResults = GitUtil.createRemoteBranch(git, localBranch, branchName, username,
					password);
			if (!MiscUtils.isPushSuccess(pushResults)) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("创建远程分支失败").build();
			}
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
		}
		return Restful.builder().code(Restful.CODE_OK).msg("创建远程分支成功").build();
	}

	@Override
	public Restful delete(String account, String branchName, String repository) {
		try (Git git = GitUtil.getGit(gogs.getBaseLocalPath() + account + File.separator + repository,
				MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository));) {
			Iterable<PushResult> pushResultIterable = GitUtil.deleteRemoteBranch(git, branchName, username, password);
			for (PushResult pushResult : pushResultIterable) {
				Collection<RemoteRefUpdate> remoteUpdates = pushResult.getRemoteUpdates();
				for (RemoteRefUpdate remoteUpdate : remoteUpdates) {
					if (remoteUpdate.getStatus() != RemoteRefUpdate.Status.OK) {
						return Restful.builder().code(Restful.CODE_ERROR).msg("删除远程分支失败").build();
					}
				}
			}
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
		}
		return Restful.builder().code(Restful.CODE_OK).msg("删除远程分支成功").build();
	}

	@Override
	public Restful getBranchList(String repository) {
		String url = MiscUtils.getGosApi(gogs.getBaseApi(), gogs.getToken(), GogsConstants.REPOS, username, repository,
				GogsConstants.BRANCHES);
		HttpResponse httpResponse = HttpRequest.get(url).execute();
		if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
			String body = httpResponse.body();
			return Restful.builder().code(Restful.CODE_OK).data(JSONUtil.parse(body)).msg("获取分支列表成功").build();
		}

		return Restful.builder().code(Restful.CODE_ERROR).msg("获取分支列表失败").build();
	}

	@Override
	public Restful rollBackLocalBranch(String account, String repository, String commitId) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		String localPath = gogs.getBaseLocalPath() + account + File.separator + repository;
		try (Git git = GitUtil.getGit(localPath, remoteUrl)) {
			GitUtil.rollbackLocalBranch(git, commitId);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_OK).msg("回滚失败，发生异常").build();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("回滚分支成功").build();
	}

	@Override
	public Restful rollBackRemoteBranch(String account, String repository, String branch, String commitId) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		String localPath = gogs.getBaseLocalPath() + account + File.separator + repository;
		try (Git git = GitUtil.getGit(localPath, remoteUrl)) {
			// GitUtil.rollbackRemoteBranch(git, branch, commitId, gogs.getUsername(),
			// gogs.getPassword());
			RevCommit commit = GitUtil.revertLocalBranch(git, commitId, branch);
			// revert失败 代表发生冲突
			if (commit == null) {
				List<String> confictList = GitUtil.getConflictFiles(git);
				String redisKey = GogsConstants.CONFLICT_KEY_REDIS + account;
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
				StringBuilder conflictDetails = new StringBuilder();
				for (Object conflictPath : redisConflictList) {
					// 获取工作区与暂存区区别
					List<DiffEntry> diffEntries = GitUtil.diff(git, false, conflictPath.toString());
					for (DiffEntry diffEntry : diffEntries) {
						conflictDetails.append(GitUtil.convertDiffEntry(git, diffEntry)).append("\n");
					}
				}

				return Restful.builder().code(Restful.CODE_ERROR).data(conflictDetails.toString()).msg("回滚失败，文件内容冲突")
						.build();
			}
			GitUtil.push(git, branch, branch, username, password);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("回滚失败，发生异常").build();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("回滚分支成功").build();
	}

	@Override
	public Restful mergeRemoteBranch(String account, String repository, String sourceBranch,
			String targetSourceBranch) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		try {
			GitUtil.mergeRemoteBranch(MiscUtils.getLocalTmpPath(gogs.getBaseLocalPath() + account, repository),
					remoteUrl, username, password, sourceBranch, targetSourceBranch);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("合并分支失败，发生异常").build();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("合并分支成功").build();
	}

	@Override
	public Restful conflictSolveAuto(String account, String repository, String branch) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		String localPath = gogs.getBaseLocalPath() + account + File.separator + repository;
		try (Git git = GitUtil.getGit(localPath, remoteUrl)) {
			// 获取远程地址的提交值
			String commitId = GitUtil.getBranchCommitId(git, branch, true);
			GitUtil.rollbackLocalBranch(git, commitId, branch);
			RedisUtil.removeKey(redisTemplate, GogsConstants.CONFLICT_KEY_REDIS + account);

			return Restful.builder().code(Restful.CODE_OK).msg("冲突自动解决成功").build();
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("冲突自动解决失败，发生异常").build();
		}
	}

	@Override
	public Restful getCommitList(String account, String repository, String branch) {
		// Set<CommitBo> result = new LinkedHashSet<>(recursionCommit(repository,
		// branch));
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		String localPath = gogs.getBaseLocalPath() + account + File.separator + repository;
		List<Commit> result = new ArrayList<>();
		try (Git git = GitUtil.getGit(localPath, remoteUrl)) {
			Iterable<RevCommit> commits = GitUtil.log(git, branch);
			for (RevCommit revCommit : commits) {
				Commit commit = new Commit();
				commit.setCommitId(revCommit.getId().getName());
				commit.setMessage(revCommit.getFullMessage());
				// commitTime是秒，时间戳是毫秒
				long timestamp = revCommit.getCommitTime();
				Date date = new Date(timestamp * 1000);
				commit.setDate(DateUtil.format(date, "yyyy-MM-dd'T'HH:mm:ss"));
				result.add(commit);
			}
		} catch (GitAPIException | IOException e) {
			log.error(e.getMessage(), e);
		}
		return Restful.builder().code(Restful.CODE_OK).msg("获取提交列表成功").data(result).build();
	}

	/**
	 * 递归获取提交列表
	 * 
	 * @param repository
	 * @param sha
	 * @return
	 */
	private List<CommitBo> recursionCommit(String repository, String sha) {
		if (CharSequenceUtil.isEmpty(sha)) {
			return Collections.emptyList();
		}
		List<CommitBo> result = new ArrayList<>();
		String url = MiscUtils.getGosApi(gogs.getBaseApi(), gogs.getToken(), GogsConstants.REPOS, username, repository,
				GogsConstants.COMMITS, sha);
		HttpResponse httpResponse = HttpRequest.get(url).execute();
		if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
			String body = httpResponse.body();
			if (JSONUtil.isTypeJSONArray(body)) {
				List<CommitBo> parents = JSONUtil.toList(body, CommitBo.class);
				result.addAll(parents);
				for (CommitBo commitBo : parents) {
					for (String parentSha : commitBo.queryParentsShas()) {
						result.addAll(recursionCommit(repository, parentSha));
					}
				}
				return result;
			}

			CommitBo commitBo = JSONUtil.toBean(httpResponse.body(), CommitBo.class);
			if (commitBo == null) {
				return result;
			}
			result.add(commitBo);
			for (String parentSha : commitBo.queryParentsShas()) {
				result.addAll(recursionCommit(repository, parentSha));
			}

		}
		return result;
	}
}
