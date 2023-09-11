/**
 *
 */
package com.sunsheen.mom.version.svn.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.svn.constants.SvnConstants;
import com.sunsheen.mom.version.svn.properties.SvnProperties;
import com.sunsheen.mom.version.svn.utils.SvnUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNErrorMessage;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.SVNLogEntry;
import org.tmatesoft.svn.core.wc.SVNRevision;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

/**
 * @author zhengfan
 * @Date 2023年7月4日
 * @Type SvnBranchServiceImpl
 */
@Service(value = "svn分支实现")
@Slf4j
public class SvnBranchServiceImpl implements RepositoryBranchService {
	private final String username;
	private final String password;
	private final SvnProperties svnProperties;

	public SvnBranchServiceImpl(SvnProperties svnProperties) {
		this.svnProperties = svnProperties;
		this.username = svnProperties.getUsername();
		this.password = svnProperties.getPassword();
	}

	@Override
	public Restful create(String projectPath, String repositoryName, String localBranch, String remoteBranch) {
		remoteBranch = SvnConstants.BRANCHES_S + remoteBranch;
		String dstUrl = svnProperties.getBaseUrl() + repositoryName + SvnConstants.SEPERATOR + remoteBranch;
		localBranch = CharSequenceUtil.isEmpty(localBranch) ? SvnConstants.TRUNK : localBranch;
		// String srcUrl = svnProperties.getBaseUrl() + repository +
		// SvnConstants.SEPERATOR + localBranch;
		String srcUrl = projectPath + SvnConstants.SEPERATOR + localBranch;
		String commitMsg = "创建分支" + remoteBranch;
		try {
			SVNCommitInfo commitInfo = SvnUtil.copy(srcUrl, dstUrl, commitMsg, username, password);
			SVNErrorMessage errorMessage = commitInfo.getErrorMessage();
			if (errorMessage == null) {
				return Restful.builder().code(Restful.CODE_OK).msg("创建分支成功").build();
			}
			return Restful.builder().code(Restful.CODE_ERROR).msg("创建分支失败" + errorMessage.getMessage()).build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("创建分支失败，发生异常").build();
		}
	}

	@Override
	public Restful delete(String projectPath, String repositoryName, String branchName) {
		branchName = SvnConstants.BRANCHES_S + branchName;
		String url = svnProperties.getBaseUrl() + repositoryName + SvnConstants.SEPERATOR + branchName;
		String commitMsg = "删除分支" + branchName;
		try {
			SVNCommitInfo commitInfo = SvnUtil.delete(url, commitMsg, username, password);
			SVNErrorMessage errorMessage = commitInfo.getErrorMessage();
			if (errorMessage == null) {
				return Restful.builder().code(Restful.CODE_OK).msg("删除分支成功").build();
			}
			return Restful.builder().code(Restful.CODE_ERROR).msg("删除分支失败" + errorMessage.getMessage()).build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("删除分支失败，发生异常").build();
		}
	}

	@Override
	public Restful getBranchList(String repository) {
		String srcUrl = svnProperties.getBaseUrl() + repository;
		String path = svnProperties.getBaseLocalPath() + SvnConstants.TMP + File.separator + repository;
		try {
			// 删除可能存在的工作区
			FileUtil.del(path);
			SvnUtil.checkout(srcUrl, path, username, password);
			File branches = FileUtil.mkdir(path + File.separator + SvnConstants.BRANCHES);
			return Restful.builder().code(Restful.CODE_OK).data(branches.list()).msg("分支列表获取成功").build();
		} catch (SVNException e) {
			e.printStackTrace();
		}
		return RepositoryBranchService.super.getBranchList(repository);
	}

	@Override
	public Restful mergeRemoteBranch(String projectPath, String repository, String sourceBranch,
			String targetSourceBranch) {
		sourceBranch = SvnConstants.BRANCHES_S + sourceBranch;
		targetSourceBranch = SvnConstants.BRANCHES_S + targetSourceBranch;
		String srcUrl = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + sourceBranch;
		String dstUrl = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + targetSourceBranch;
		// String path = svnProperties.getBaseLocalPath() + account + File.separator +
		// SvnConstants.TMP + File.separator + repository;
		try {
			// 删除临时目录下的该工程
			FileUtil.del(projectPath);
			SvnUtil.checkout(srcUrl, projectPath, username, password);
			SvnUtil.mergeBranch(dstUrl, projectPath, username, password);
			SvnUtil.commit(projectPath, username, password);
			return Restful.builder().code(Restful.CODE_OK).msg("合并分支成功").build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("合并分支失败，发生异常").build();
		}
	}

	@Override
	public Restful rollBackLocalBranch(String projectPath, String repository, String commitId) {
		// String path = svnProperties.getBaseLocalPath() + account + File.separator +
		// repository;
		try {
			long[] rivision = SvnUtil.update(projectPath, Long.parseLong(commitId), username, password);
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
	public Restful revertLocalBranch(String projectPath, String repositoryName, String branch, String commitId) {
		branch = SvnConstants.BRANCHES_S + branch;
		String srcUrl = svnProperties.getBaseUrl() + repositoryName + SvnConstants.SEPERATOR + branch;
		// 反向合并，回滚且不会删除任何提交记录， git中的revert相当于svn中的反向合并
		try {
			SvnUtil.mergeReverseBranch(srcUrl, projectPath, SVNRevision.parse(commitId), username, password);
			return Restful.builder().code(Restful.CODE_OK).build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("revert失败").build();
		}

	}

	@Override
	public Restful rollBackRemoteBranch(String projectPath, String repository, String branch, String commitId) {
		branch = SvnConstants.BRANCHES_S + branch;
		String srcUrl = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + branch;
		// String path = svnProperties.getBaseLocalPath() + account + File.separator +
		// SvnConstants.TMP + File.separator + repository;
		
		try {
			// 删除临时目录下工程
			FileUtil.del(projectPath);
			SvnUtil.checkout(srcUrl, projectPath, username, password);
			// 反向合并，回滚且不会删除任何提交记录
			SvnUtil.mergeReverseBranch(srcUrl, projectPath, SVNRevision.parse(commitId), username, password);
			SvnUtil.commit(projectPath, username, password);
			return Restful.builder().code(Restful.CODE_OK).msg("回滚分支成功").build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			// 这里要不要加一个status判断冲突
			return Restful.builder().code(Restful.CODE_ERROR).msg("回滚分支失败，发生异常").build();
		}
	}

	@Override
	public Restful conflictSolveAuto(String projectPath, String repository, String branch) {
		// 回滚到远程HEAD，即相当于放弃了本地所有更改，svn冲突状态不能直接回滚，可以使用dosolve解决冲突
		// String path = svnProperties.getBaseLocalPath() + account + File.separator +
		// repository;
		try {
			// List<SVNStatus> statusList = SvnUtil.status(path, username, password);
			SvnUtil.resolve(projectPath, username, password);
			SvnUtil.revert(projectPath);
			SvnUtil.update(projectPath, username, password);
			return Restful.builder().code(Restful.CODE_OK).msg("冲突自动解决成功").build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("冲突自动解决失败，发生异常").build();
		}
	}

	@Override
	public Restful getCommitList(String projectPath, String repository, String branch) {
		// String path = svnProperties.getBaseLocalPath() + account + File.separator +
		// repository;
		List<Commit> result = new ArrayList<>();
		try {
			List<SVNLogEntry> logEntries = SvnUtil.log(new File[] { new File(projectPath) }, SVNRevision.create(1),
					SVNRevision.HEAD, 100, username, password);
			for (SVNLogEntry svnLogEntry : logEntries) {
				Commit commit = new Commit();
				commit.setCommitId(svnLogEntry.getRevision() + "");
				commit.setMessage(svnLogEntry.getMessage());
				commit.setDate(DateUtil.format(
						DateUtil.convertTimeZone(svnLogEntry.getDate(), TimeZone.getTimeZone("GMT+8:00")),
						"yyyy-MM-dd'T'HH:mm:ss"));
				result.add(commit);
			}
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
		}
		return Restful.builder().code(Restful.CODE_OK).data(result).build();
	}

}
