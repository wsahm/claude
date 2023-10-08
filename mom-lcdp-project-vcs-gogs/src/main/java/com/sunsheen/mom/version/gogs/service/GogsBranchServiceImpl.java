/**
 *
 */
package com.sunsheen.mom.version.gogs.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.BranchListDto;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.date.DateUtil;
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

    public GogsBranchServiceImpl(GogsProperties gogs) {
        this.gogs = gogs;
        this.username = gogs.getUsername();
        this.password = gogs.getPassword();
    }

    @Override
    public Restful create(String projectPath, String repositoryName, String localBranch, String branchName) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
            Iterable<PushResult> pushResults = GitUtil.createRemoteBranch(git, localBranch, branchName, username, password);
            if (!MiscUtils.isPushSuccess(pushResults)) {
                return Restful.builder().code(Restful.CODE_ERROR).msg("创建远程分支失败").build();
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return Restful.builder().code(Restful.CODE_OK).msg("创建远程分支成功").build();
    }

    @Override
    public Restful delete(String projectPath, String repositoryName, String branchName) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
            Iterable<PushResult> pushResultIterable = GitUtil.deleteRemoteBranch(git, branchName, username, password);
            for (PushResult pushResult : pushResultIterable) {
                Collection<RemoteRefUpdate> remoteUpdates = pushResult.getRemoteUpdates();
                for (RemoteRefUpdate remoteUpdate : remoteUpdates) {
                    if (remoteUpdate.getStatus() != RemoteRefUpdate.Status.OK) {
                        return Restful.builder().code(Restful.CODE_ERROR).msg("删除远程分支失败").build();
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return Restful.builder().code(Restful.CODE_OK).msg("删除远程分支成功").build();
    }

    @Override
    @Deprecated
    public Restful getBranchList(String repository) {
        String baseApi = gogs.getBaseGogsUrl() + "/api/v1";
        String url = MiscUtils.getGosApi(baseApi, gogs.getToken(), GogsConstants.REPOS, username, repository, GogsConstants.BRANCHES);
        HttpResponse httpResponse = HttpRequest.get(url).execute();
        if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
            String body = httpResponse.body();
            return Restful.builder().code(Restful.CODE_OK).data(JSONUtil.parse(body)).msg("获取分支列表成功").build();
        }

        return Restful.builder().code(Restful.CODE_ERROR).msg("获取分支列表失败").build();
    }
    
    @Override
    public Restful<List<BranchListDto>> getBranchList(String projectPath, String repositoryName) {
    	String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
        	List<Ref> branchRefList = GitUtil.branchAll(git);
        	List<BranchListDto> result = new ArrayList<>();
        	for (Ref branchRefItem : branchRefList) {
        		BranchListDto branchListDto = new BranchListDto(branchRefItem.getName().replace(Constants.R_HEADS, ""));
				result.add(branchListDto);
			}
        	return Restful.<List<BranchListDto>>builder().code(Restful.CODE_OK).data(result).build();
    		
        } catch (Exception e) {
        	log.error(e.getMessage(), e);
            return Restful.<List<BranchListDto>>builder().code(Restful.CODE_ERROR).msg("获取分支列表失败，发生异常").build();
		}
    }

    @Override
	public Restful<String> getBranchCommitId(String projectPath, String repositoryName) {
    	String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
        	String commitId = GitUtil.getBranchCommitId(git, remoteUrl, false);
        	return Restful.<String>builder().code(Restful.CODE_OK).data(commitId).build();
        } catch (Exception e) {
        	log.error(e.getMessage(), e);
            return Restful.<String>builder().code(Restful.CODE_ERROR).msg("获取分支提交失败，发生异常").build();
		}
	}

	@Override
    public Restful mergeRemoteBranch(String projectPath, String repositoryName, String sourceBranch, String targetSourceBranch) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try {
            GitUtil.mergeRemoteBranch(projectPath, remoteUrl, username, password, sourceBranch, targetSourceBranch);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("合并分支失败，发生异常").build();
        }
        return Restful.builder().code(Restful.CODE_OK).msg("合并分支成功").build();
    }
    
    @Override
    public Restful rollBackLocalBranch(String projectPath, String repositoryName, String commitId) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
            GitUtil.rollbackLocalBranch(git, commitId);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_OK).msg("回滚失败，发生异常").build();
        }
        return Restful.builder().code(Restful.CODE_OK).msg("回滚分支成功").build();
    }

    @Override
    public Restful<RevCommit> revertLocalBranch(String projectPath, String repositoryName, String branch, String commitId) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
            RevCommit commit = GitUtil.revertLocalBranch(git, commitId, branch);
            return Restful.<RevCommit>builder().code(Restful.CODE_OK).data(commit).build();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Restful.<RevCommit>builder().code(Restful.CODE_ERROR).msg("回滚失败，发生异常").build();
        }
    }  

    @Override
    public Restful conflictSolveAuto(String projectPath, String repositoryName, String branch) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl)) {
            // 获取远程地址的提交值
            String commitId = GitUtil.getBranchCommitId(git, branch, true);
            GitUtil.rollbackLocalBranch(git, commitId, branch);
            return Restful.builder().code(Restful.CODE_OK).msg("冲突自动解决成功").build();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("冲突自动解决失败，发生异常").build();
        }
    }

    @Override
    public Restful getCommitList(String projectPath, String repository, String branch) {
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repository);
        List<Commit> result = new ArrayList<>();
        try (Git git = GitUtil.getGit(projectPath, remoteUrl)) {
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
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return Restful.builder().code(Restful.CODE_OK).msg("获取提交列表成功").data(result).build();
    }

}
