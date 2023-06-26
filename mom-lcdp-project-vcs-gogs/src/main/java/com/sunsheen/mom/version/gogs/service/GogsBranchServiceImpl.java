/**
 * 
 */
package com.sunsheen.mom.version.gogs.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;
import com.sunsheen.mom.version.gogs.pojo.CommitBo;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type GogsServiceImpl
 */
@Service
public class GogsBranchServiceImpl implements RepositoryBranchService {
	@Autowired
	private GogsProperties gogs;

	@Override
	public Restful delete(String branchName, String repository) {
		try (Git git = GitUtil.getGit(gogs.getBaseLocalPath()+repository, MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository));) {
			Iterable<PushResult> pushResultIterable = GitUtil.deleteRemoteBranch(git, branchName, gogs.getUsername(),gogs.getPassword());
			for (PushResult pushResult : pushResultIterable) {
				Collection<RemoteRefUpdate> remoteUpdates = pushResult.getRemoteUpdates();
                for (RemoteRefUpdate remoteUpdate : remoteUpdates) {
                    if (remoteUpdate.getStatus() != RemoteRefUpdate.Status.OK) {
                        return Restful.builder().code(Restful.CODE_ERROR).msg("删除远程分支失败").build();
                    }
                }
			}
		} catch (IOException | GitAPIException e) {
			e.printStackTrace();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("删除远程分支成功").build();
	}

	@Override
	public Restful create(String branchName, String repository) {
		return create(null,branchName, repository);
	}

	
	@Override
	public Restful create(String localBranch, String branchName, String repository) {
		try (Git git = GitUtil.getGit(gogs.getBaseLocalPath()+repository, MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository));) {
			Iterable<PushResult> pushResults = GitUtil.createRemoteBranch(git, localBranch,branchName,gogs.getUsername(),gogs.getPassword());
			for (PushResult pushResult : pushResults) {
				Collection<RemoteRefUpdate> remoteRefUpdates = pushResult.getRemoteUpdates();
				for (RemoteRefUpdate remoteUpdate : remoteRefUpdates) {
                    if (remoteUpdate.getStatus() != RemoteRefUpdate.Status.OK) {
                        return Restful.builder().code(Restful.CODE_ERROR).msg("创建远程分支失败").build();
                    }
                }
				
			}
		} catch (IOException | GitAPIException e) {
			e.printStackTrace();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("创建远程分支成功").build();
	}

	@Override
	public Restful getBranchList(String repository) {
		String url = MiscUtils.getGosApi(gogs.getBaseApi(), gogs.getToken(), GogsConstants.REPOS,gogs.getUsername(),repository,GogsConstants.BRANCHES);
		HttpResponse httpResponse = HttpRequest.get(url).execute();
		if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
			String body = httpResponse.body();
			return Restful.builder().code(Restful.CODE_OK).data(JSONUtil.parse(body)).msg("获取分支列表成功").build();
		}
		
		return Restful.builder().code(Restful.CODE_ERROR).msg("获取分支列表失败").build();
	}
	
	@Override
	public Restful rollBackLocalBranch(String repository, String branch, String commitId) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		String localPath = gogs.getBaseLocalPath()+repository;
		try (Git git = GitUtil.getGit(localPath, remoteUrl)) {
			GitUtil.rollbackLocalBranch(git, commitId);
		} catch (Exception e) {
			e.printStackTrace();
			return Restful.builder().code(Restful.CODE_OK).msg("回滚失败，发生异常").build();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("回滚分支成功").build();
	}

	@Override
	public Restful rollBackRemoteBranch(String repository, String branch, String commitId) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		String localPath = gogs.getBaseLocalPath()+repository;
		try (Git git = GitUtil.getGit(localPath, remoteUrl)) {
			GitUtil.rollbackRemoteBranch(git, branch, commitId, gogs.getUsername(), gogs.getPassword());
		} catch (Exception e) {
			e.printStackTrace();
			return Restful.builder().code(Restful.CODE_OK).msg("回滚失败，发生异常").build();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("回滚分支成功").build();
	}

	@Override
	public Restful mergeRemoteBranch(String repository, String sourceBranch, String targetSourceBranch) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		try {
			GitUtil.mergeRemoteBranch(MiscUtils.getLocalTmpPath(gogs.getBaseLocalPath(), repository), remoteUrl, gogs.getUsername(), gogs.getPassword(), sourceBranch, targetSourceBranch);
		} catch (Exception e) {
			e.printStackTrace();
			return Restful.builder().code(Restful.CODE_ERROR).msg("合并分支失败，发生异常").build();
		}
		return Restful.builder().code(Restful.CODE_OK).msg("合并分支成功").build();
	}
	@Override
	public Restful conflictSolve(String repository, String branch) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		String localPath = gogs.getBaseLocalPath()+repository;
		try (Git git = GitUtil.getGit(localPath, remoteUrl)) {
			String commitId = GitUtil.getBranchCommitId(git, branch,true);
			GitUtil.rollbackLocalBranch(git, commitId, branch);
			return Restful.builder().code(Restful.CODE_OK).msg("冲突解决，回滚了分支至未冲突情况，请重新提交").build();
		} catch (Exception e) {
			e.printStackTrace();
			return Restful.builder().code(Restful.CODE_ERROR).msg("发生异常").build();
		}
	}

	@Override
	public Restful getCommitList(String repository, String branch) {
		Set<CommitBo> result = new LinkedHashSet<>(recursionCommit(repository, branch));
		
		return Restful.builder().code(Restful.CODE_OK).data(result).build();
	}
	/**
	 * 递归获取提交列表
	 * @param repository
	 * @param sha
	 * @return
	 */
	private List<CommitBo> recursionCommit(String repository,String sha) {
		if (CharSequenceUtil.isEmpty(sha)) {
			return Collections.emptyList();
		}
		List<CommitBo> result = new ArrayList<>();
		String url = MiscUtils.getGosApi(gogs.getBaseApi(), gogs.getToken(), GogsConstants.REPOS,gogs.getUsername(),repository,GogsConstants.COMMITS,sha);
		HttpResponse httpResponse = HttpRequest.get(url).execute();
		if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
			String body = httpResponse.body();
			if (JSONUtil.isTypeJSONArray(body)) {
				List<CommitBo> parents = JSONUtil.toList(body, CommitBo.class);
				result.addAll(parents);
				for (CommitBo commitBo : parents) {
					for (String parentSha:commitBo.queryParentsShas()) {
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
			for (String parentSha:commitBo.queryParentsShas()) {
				result.addAll(recursionCommit(repository, parentSha));
			}
	
		}
		return result;
	}
	
	
}
