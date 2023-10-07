package com.sunsheen.mom.version.gogs.service;

import java.io.IOException;
import java.util.List;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.MergeResult;
import org.eclipse.jgit.api.MergeResult.MergeStatus;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.PushResult;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.io.FileUtil;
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

    public GogsCodeServiceImpl(GogsProperties gogs) {
        this.gogs = gogs;
        this.username = gogs.getUsername();
        this.password = gogs.getPassword();
    }

    @Override
	public Restful<String> getCurrentBranch(String projectPath, String repositoryName) {
    	String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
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
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
            PullResult result = GitUtil.pull(git);
            if (result.isSuccessful()) {
                return Restful.<List<String>>builder().code(Restful.CODE_OK).msg("操作成功").build();
            } else {
                // 冲突文件列表
                MergeResult mergeResult = result.getMergeResult();
                if (mergeResult.getMergeStatus() == MergeStatus.CONFLICTING) {
                    List<String> conflictFiles = GitUtil.getConflictFiles(git);
                    return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("操作失败，文件冲突").data(conflictFiles).build();
                }
            }
            return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("操作失败").build();
        } catch (IOException | GitAPIException e) {
            log.error(e.getMessage(), e);
            return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("操作失败，发生异常" + e.getMessage()).build();
        }

    }

    @Override
    public Restful push(String projectPath, String repositoryName, String commitMsg) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
            GitUtil.add(git);
            RevCommit revCommit = GitUtil.commit(git, commitMsg);
            Iterable<PushResult> pushResults = GitUtil.push(git, username, password);
            if (!MiscUtils.isPushSuccess(pushResults)) {
                return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败").build();
            }
            
            Commit commit = MiscUtils.convertRevCommitToCommit(revCommit); 
            
            return Restful.builder().code(Restful.CODE_OK).data(commit).msg("推送成功").build();
        } catch (IOException | GitAPIException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败，发生异常").build();
        }
        
    }

    @Override
    public Restful clone(String projectPath, String repositoryName, boolean isForce) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        if (FileUtil.exist(projectPath) && !isForce) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("克隆失败，该地址下已有文件存在").build();
        }
        FileUtil.del(projectPath);
        try (Git git = GitUtil.cloneRepository(projectPath, remoteUrl, username, password)) {

        } catch (GitAPIException | IOException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("克隆失败，发生异常").build();
        }

        return null;
    }

    @Override
    public Restful<List<String>> getConflictFiles(String projectPath, String repositoryName) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, MiscUtils.getGitRemoteRepositoryUrl(remoteUrl, repositoryName), username, password)) {
            List<String> conflictFiles = GitUtil.getConflictFiles(git);
            return Restful.<List<String>>builder().data(conflictFiles).build();
        } catch (IOException | GitAPIException e) {
            e.printStackTrace();
            return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("获取冲突信息失败，发生异常").build();
        }
    }

    @Override
    public Restful<String> getConflictInfo(String projectPath, String repositoryName, List<Object> redisConflictList) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, MiscUtils.getGitRemoteRepositoryUrl(remoteUrl, repositoryName), username, password)) {
            StringBuilder conflictDetails = new StringBuilder();
            for (Object conflictPath : redisConflictList) {
                // 获取工作区与暂存区区别
                List<DiffEntry> diffEntries = GitUtil.diff(git, false, conflictPath.toString());
                for (DiffEntry diffEntry : diffEntries) {
                    conflictDetails.append(GitUtil.convertDiffEntry(git, diffEntry)).append("\n");
                }
            }
            return Restful.<String>builder().code(Restful.CODE_OK).data(conflictDetails.toString()).msg("获取冲突内容成功").build();
        } catch (IOException | GitAPIException e) {
            e.printStackTrace();
            return Restful.<String>builder().code(Restful.CODE_ERROR).msg("获取冲突信息失败，发生异常").build();
        }
    }

    @Override
    public Restful<List<DiffEntry>> diffHead(String projectPath, String repositoryName, String conflictPath) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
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
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
            String s1 = GitUtil.convertDiffEntry(git, diffEntry);
            return Restful.<String>builder().data(s1).build();
        } catch (GitAPIException | IOException e) {
            e.printStackTrace();
        }
        return Restful.<String>builder().code(Restful.CODE_ERROR).build();
    }

}
