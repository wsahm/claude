/**
 * 
 */
package com.sunsheen.mom.version.gogs.service;

import java.io.IOException;
import java.util.Collection;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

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
		
		return RepositoryBranchService.super.getBranchList(repository);
	}

	
}
