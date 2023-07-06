/**
 * 
 */
package com.sunsheen.mom.version.svn.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNErrorMessage;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.wc.SVNRevision;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.svn.properties.SvnProperties;
import com.sunsheen.mom.version.svn.utils.SvnUtil;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhengfan
 * @Date 2023年7月4日
 * @Type SvnBranchServiceImpl
 */
@Service(value = "svn分支实现")
@Slf4j
public class SvnBranchServiceImpl implements RepositoryBranchService{
	private static final String SEPERATOR = "/";
	private static final String TRUNK = "trunk";
	
	@Autowired
	private SvnProperties svnProperties;
	
	
	@Override
	public Restful delete(String branchName, String repository) {
		String url = svnProperties.getBaseUrl() + repository + SEPERATOR + branchName;
		try {
			SVNCommitInfo commitInfo = SvnUtil.deleteBranch(url, "删除分支", svnProperties.getUsername(), svnProperties.getPassword());
			SVNErrorMessage errorMessage = commitInfo.getErrorMessage();
			if (errorMessage == null) {
				return Restful.builder().code(Restful.CODE_OK).msg("删除分支成功").build();
			}
			return Restful.builder().code(Restful.CODE_ERROR ).msg("删除分支失败"+errorMessage.getMessage()).build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("删除分支失败，发生异常").build();
		}
	}

	@Override
	public Restful create(String localBranch, String branchName, String repository) {
		String url = svnProperties.getBaseUrl() + repository + SEPERATOR + branchName;
		localBranch = CharSequenceUtil.isEmpty(localBranch) ? TRUNK : localBranch;
		String srcUrl = svnProperties.getBaseUrl() + repository + SEPERATOR + localBranch;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
        String commitMsg = "创建分支"+branchName;
		try {
			SVNCommitInfo commitInfo = SvnUtil.createBranch(srcUrl, url, commitMsg, username, password);
			SVNErrorMessage errorMessage = commitInfo.getErrorMessage();
			if (errorMessage == null) {
				return Restful.builder().code(Restful.CODE_OK).msg("创建分支成功").build();
			}
			return Restful.builder().code(Restful.CODE_ERROR ).msg("创建分支失败"+errorMessage.getMessage()).build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("创建分支失败，发生异常").build();
		}
	}

	@Override
	public Restful mergeRemoteBranch(String repository, String sourceBranch, String targetSourceBranch) {
		String srcUrl = svnProperties.getBaseUrl() + repository + SEPERATOR + sourceBranch;
		String dstUrl = svnProperties.getBaseUrl() + repository + SEPERATOR + targetSourceBranch;
		String path = svnProperties.getBaseLocalPath() + "tmp/" + repository;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
		try {
			SvnUtil.checkout(srcUrl, path, username, password);
			SvnUtil.mergeBranch(dstUrl, path, username, password);
			SvnUtil.commit(path, username, password);
			return Restful.builder().code(Restful.CODE_OK).msg("合并分支成功").build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
		}
		return RepositoryBranchService.super.mergeRemoteBranch(repository, sourceBranch, targetSourceBranch);
	}

	@Override
	public Restful rollBackLocalBranch(String repository, String branch, String commitId) {
		String path = svnProperties.getBaseLocalPath() + repository + SEPERATOR + branch;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
        
        try {
			long[] rivision = SvnUtil.update(path, Long.parseLong(commitId), username, password);
			if (rivision.length > 0 && rivision[0] > 0) {
				return Restful.builder().code(Restful.CODE_OK).msg("回滚本地代码成功").build();
			}
			return Restful.builder().code(Restful.CODE_ERROR).msg("回滚本地代码失败").build();
		} catch (NumberFormatException | SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("回滚本地代码失败，发生异常").build();
		}
	}

	@Override
	public Restful rollBackRemoteBranch(String repository, String branch, String commitId) {
		String srcUrl = svnProperties.getBaseUrl() + repository + SEPERATOR + branch;
		String path = svnProperties.getBaseLocalPath() + "tmp/" + repository;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
		try {
			SvnUtil.checkout(srcUrl, path, username, password);
			SvnUtil.mergeReverseBranch(srcUrl, path, SVNRevision.parse(commitId), username, password);
			SvnUtil.commit(path, username, password);
			return Restful.builder().code(Restful.CODE_OK).msg("回滚分支成功").build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
		}
		return RepositoryBranchService.super.rollBackRemoteBranch(repository, branch, commitId);
	}

	@Override
	public Restful conflictSolve(String repository, String branch) {
		return RepositoryBranchService.super.conflictSolve(repository, branch);
	}

	@Override
	public Restful getBranchList(String repository) {
		return RepositoryBranchService.super.getBranchList(repository);
	}

	@Override
	public Restful getCommitList(String repository, String branch) {
		return RepositoryBranchService.super.getCommitList(repository, branch);
	}

}
