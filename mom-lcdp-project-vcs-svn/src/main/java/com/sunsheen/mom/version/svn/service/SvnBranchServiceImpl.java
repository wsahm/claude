/**
 * 
 */
package com.sunsheen.mom.version.svn.service;

import java.io.File;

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

import cn.hutool.core.io.FileUtil;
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
	private static final String BRANCHES = "branches";
	private static final String TAGS = "tags";
	private static final String TMP = "tmp";
	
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
		String dstUrl = svnProperties.getBaseUrl() + repository + SEPERATOR + branchName;
		localBranch = CharSequenceUtil.isEmpty(localBranch) ? TRUNK : localBranch;
		String srcUrl = svnProperties.getBaseUrl() + repository + SEPERATOR + localBranch;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
        String commitMsg = "创建分支"+branchName;
		try {
			SVNCommitInfo commitInfo = SvnUtil.createBranch(srcUrl, dstUrl, commitMsg, username, password);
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
		String path = svnProperties.getBaseLocalPath() + TMP + File.separator + repository;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
		try {
			// 删除临时目录下的该工程
			FileUtil.del(path);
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
		String path = svnProperties.getBaseLocalPath() + TMP + File.separator + repository;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
		try {
			// 删除临时目录下工程
			FileUtil.del(path);
			SvnUtil.checkout(srcUrl, path, username, password);
			// 反向合并，回滚且不会删除任何提交记录
			SvnUtil.mergeReverseBranch(srcUrl, path, SVNRevision.parse(commitId), username, password);
			SvnUtil.commit(path, username, password);
			return Restful.builder().code(Restful.CODE_OK).msg("回滚分支成功").build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			// 这里要不要加一个status判断冲突
			return Restful.builder().code(Restful.CODE_ERROR).msg("回滚分支失败，发生异常").build();
		}
	}

	@Override
	public Restful conflictSolve(String repository, String branch) {
		// 回滚到远程HEAD，即相当于放弃了本地所有更改，svn冲突状态不能直接回滚，可以使用dosolve解决冲突
		String path = svnProperties.getBaseLocalPath() + repository;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
        try {
        	//List<SVNStatus> statusList = SvnUtil.status(path, username, password);
        	SvnUtil.resolve(path, username, password);
        	SvnUtil.revert(path);
        	SvnUtil.update(path, username, password);
        	return Restful.builder().code(Restful.CODE_OK).msg("冲突自动解决成功").build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("冲突自动解决失败，发生异常").build();
		}
	}

	@Override
	public Restful getBranchList(String repository) {
		String srcUrl = svnProperties.getBaseUrl() + repository;
		String path = svnProperties.getBaseLocalPath() + TMP + File.separator + repository;
		String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
        try {
        	// 删除可能存在的工作区
        	FileUtil.del(path);
			SvnUtil.checkout(srcUrl, path, username, password);
			File branches = FileUtil.mkdir(path+File.separator+BRANCHES);
			return Restful.builder().code(Restful.CODE_OK).data(branches.list()).msg("分支列表获取成功").build();
		} catch (SVNException e) {
			e.printStackTrace();
		}
		return RepositoryBranchService.super.getBranchList(repository);
	}

	@Override
	public Restful getCommitList(String repository, String branch) {
		return RepositoryBranchService.super.getCommitList(repository, branch);
	}

}
