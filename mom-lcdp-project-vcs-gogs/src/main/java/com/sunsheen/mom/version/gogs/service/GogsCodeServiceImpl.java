package com.sunsheen.mom.version.gogs.service;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

import org.eclipse.jgit.api.CheckoutCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.MergeResult;
import org.eclipse.jgit.api.MergeResult.MergeStatus;
import org.eclipse.jgit.api.PullCommand;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.GitUtil;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

/**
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
	private final String orgName;

	public GogsCodeServiceImpl(GogsProperties gogs) {
		this.gogs = gogs;
		this.username = gogs.getUsername();
		this.password = gogs.getPassword();
		this.orgName = StrUtil.isBlank(gogs.getOrgName()) ? gogs.getUsername() : gogs.getOrgName();
	}

	@Override
	public Restful<String> getCurrentBranch(String projectPath, String repositoryName) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
			String branchName = GitUtil.currentBranch(git);

			return Restful.<String>builder().code(Restful.CODE_OK).data(branchName).build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.<String>builder().code(Restful.CODE_ERROR).msg("操作失败，发生异常" + e.getMessage()).build();
		}

	}

	@Override
	public Restful<List<String>> pull(String projectPath, String repositoryName) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
			PullResult result = GitUtil.pull(git, username, password);
			if (result.isSuccessful()) {
				return Restful.<List<String>>builder().code(Restful.CODE_OK).msg("操作成功").build();
			} else {
				// 冲突文件列表
				MergeResult mergeResult = result.getMergeResult();
				if (mergeResult.getMergeStatus() == MergeStatus.CONFLICTING) {
					List<String> conflictFiles = GitUtil.getConflictFiles(git);
					return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("操作失败，文件冲突").data(conflictFiles)
							.build();
				}
			}
			return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("操作失败").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("操作失败，发生异常" + e.getMessage()).build();
		}
	}

	@Override
	public Restful commit(String projectPath, String repositoryName, String commitMsg) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
//			GitUtil.add(git);
			GitUtil.addChanges(git);
//			GitUtil.addU(git);
			RevCommit revCommit = GitUtil.commit(git, commitMsg);
			Commit commit = MiscUtils.convertRevCommitToCommit(revCommit);
			return Restful.builder().code(Restful.CODE_OK).data(commit).msg("提交成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("提交失败，发生异常  " + e.getMessage()).build();
		}
	}

	@Override
	public Restful<?> push(String projectPath, String repositoryName) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
			Iterable<PushResult> pushResults = GitUtil.push(git, username, password);
			if (!MiscUtils.isPushSuccess(pushResults)) {
				log.error("{} 代码推送失败", repositoryName);
				return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败").build();
			}
			return Restful.builder().code(Restful.CODE_OK).msg("推送成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败，发生异常  " + e.getMessage()).build();
		}

	}

	@Override
	public Restful commitAndPush(String projectPath, String repositoryName, String commitMsg) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
//			GitUtil.add(git);
//			GitUtil.addU(git);
			GitUtil.addChanges(git);
			RevCommit revCommit = GitUtil.commit(git, commitMsg);
			Iterable<PushResult> pushResults = GitUtil.push(git, username, password);
			if (!MiscUtils.isPushSuccess(pushResults)) {
				log.error("{} 代码推送失败", repositoryName);
				return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败").build();
			}

			Commit commit = MiscUtils.convertRevCommitToCommit(revCommit);

			return Restful.builder().code(Restful.CODE_OK).data(commit).msg("推送成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败，发生异常  " + e.getMessage()).build();
		}

	}

	@Override
	public Restful push(String projectPath, String repositoryName, String commitMsg, List<String> filePaths) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
			for (String filePath : filePaths) {
				GitUtil.add(git, filePath);
				GitUtil.addU(git, filePath);
			}
			RevCommit revCommit = GitUtil.commit(git, commitMsg);
			Iterable<PushResult> pushResults = GitUtil.push(git, username, password);
			if (!MiscUtils.isPushSuccess(pushResults)) {
				log.error("{} 代码推送失败", repositoryName);
				return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败").build();
			}
			Commit commit = MiscUtils.convertRevCommitToCommit(revCommit);
			return Restful.builder().code(Restful.CODE_OK).data(commit).msg("推送成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败，发生异常  " + e.getMessage()).build();
		}
	}

	@Override
	public Restful clone(String rootPath, String repositoryName, boolean isForce) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		String projectPath = Paths.get(rootPath, repositoryName).toString();
		try (Git git = GitUtil.cloneRepository(projectPath, remoteUrl, username, password)) {
		} catch (GitAPIException | IOException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("克隆失败，发生异常").build();
		}
		return Restful.builder().msg("克隆成功").build();
	}

	@Override
	public Restful<List<String>> getConflictFiles(String projectPath, String repositoryName) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, MiscUtils.getGitRemoteRepositoryUrl(remoteUrl, repositoryName),
				username, password)) {
			List<String> conflictFiles = GitUtil.getConflictFiles(git);
			return Restful.<List<String>>builder().data(conflictFiles).build();
		} catch (IOException | GitAPIException e) {
			e.printStackTrace();
			return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("获取冲突信息失败，发生异常").build();
		}
	}

	@Override
	public Restful<String> getConflictInfo(String projectPath, String repositoryName, List<Object> redisConflictList) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, MiscUtils.getGitRemoteRepositoryUrl(remoteUrl, repositoryName),
				username, password)) {
			StringBuilder conflictDetails = new StringBuilder();
			for (Object conflictPath : redisConflictList) {
				// 获取工作区与暂存区区别
				List<DiffEntry> diffEntries = GitUtil.diff(git, false, conflictPath.toString());
				for (DiffEntry diffEntry : diffEntries) {
					conflictDetails.append(GitUtil.convertDiffEntry(git, diffEntry)).append("\n");
				}
			}
			return Restful.<String>builder().code(Restful.CODE_OK).data(conflictDetails.toString()).msg("获取冲突内容成功")
					.build();
		} catch (IOException | GitAPIException e) {
			e.printStackTrace();
			return Restful.<String>builder().code(Restful.CODE_ERROR).msg("获取冲突信息失败，发生异常").build();
		}
	}

	@Override
	public Restful<List<DiffEntry>> diffHead(String projectPath, String repositoryName, String conflictPath) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
			List<DiffEntry> diffEntries = GitUtil.diffHead(git, conflictPath);
			return Restful.<List<DiffEntry>>builder().data(diffEntries).build();
		} catch (GitAPIException | IOException e) {
			e.printStackTrace();
		}
		return Restful.<List<DiffEntry>>builder().code(Restful.CODE_ERROR).build();
	}

	@Override
	public Restful<String> convertDiffEntry(String projectPath, String repositoryName, DiffEntry diffEntry) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
			String s1 = GitUtil.convertDiffEntry(git, diffEntry);
			return Restful.<String>builder().data(s1).build();
		} catch (GitAPIException | IOException e) {
			e.printStackTrace();
		}
		return Restful.<String>builder().code(Restful.CODE_ERROR).build();
	}

	@Override
	public Restful pullEnforceConflictResolution(String projectBackendWork, String projectName) {
		// 获取远程仓库的URL
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getUrl(), orgName, projectName);
		try (Git git = GitUtil.getGit(projectBackendWork, remoteUrl, username, password)) {
			GitUtil.addU(git);
			GitUtil.commit(git, "提交本地修改");

			// 创建PullCommand并设置合并策略为OURS，表示在冲突时优先使用本地代码
			PullCommand pull = git.pull();
			pull.setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password));
			// TODO 现在冲突了就暂时报错不让提交
//            pull.setStrategy(MergeStrategy.OURS);
			// 执行pull操作
			PullResult result = pull.call();

			// 如果pull操作成功，返回成功响应
			if (result.isSuccessful()) {
				return Restful.<List<String>>builder().code(Restful.CODE_OK).msg("操作成功").build();
			}

			// 如果pull操作失败，检查是否有冲突
			MergeResult mergeResult = result.getMergeResult();
			if (mergeResult.getMergeStatus() == MergeStatus.CONFLICTING) {
				// 获取冲突文件列表
				List<String> conflictFiles = GitUtil.getConflictFiles(git);
				// TODO 现在冲突了就暂时报错不让提交
//                return Restful.error("存在文件冲突，请联系管理员处理", conflictFiles);
				// 遍历冲突文件，强制使用本地版本解决冲突
				for (String file : conflictFiles) {
					git.checkout().addPath(file).setStage(CheckoutCommand.Stage.OURS).call();
				}

				// 将解决冲突后的文件添加到暂存区并提交
				GitUtil.addU(git);
				GitUtil.commit(git, "强制合并冲突");

				// 返回成功响应
				return Restful.<List<String>>builder().code(Restful.CODE_OK).msg("操作成功").build();
			}
			// 如果pull操作失败且没有冲突，返回失败响应
			return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("操作失败").build();
		} catch (IOException | GitAPIException e) {
			e.printStackTrace();
			// 捕获异常并记录日志，返回失败响应
			log.error(e.getMessage(), e);
			return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("操作失败，发生异常" + e.getMessage()).build();
		}
	}

}
