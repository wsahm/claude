/**
 *
 */
package com.sunsheen.mom.version.gogs.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevTag;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.transport.PushResult;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.constants.CodeConstants;
import com.sunsheen.mom.version.common.pojo.ProjectReleaseDto;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhengfan
 * @Date 2023年7月12日
 * @Type GogsTagServiceImpl
 */
@Service("gogs tag实现")
@Slf4j
public class GogsTagServiceImpl implements RepositoryTagService {
	private final String username;
	private final String password;

	private final GogsProperties gogs;

	public GogsTagServiceImpl(GogsProperties gogs) {
		this.gogs = gogs;
		this.username = gogs.getUsername();
		this.password = gogs.getPassword();
	}

	@Override
	public Restful createRelease(String projectPath, String repositoryName, String tagName, String commitId,
			String tagMessage) {
		if (!FileUtil.exist(projectPath)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("您尚未拉取工程，暂无法发布版本").build();
		}
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
			// 创建本地tag
			GitUtil.tag(git, tagName, tagMessage, commitId);
			// 可能需要权限验证
			Iterable<PushResult> pushResults = GitUtil.pushTag(git, tagName, username, password);
			if (!MiscUtils.isPushSuccess(pushResults)) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("版本发布失败").build();
			}

			return Restful.builder().code(Restful.CODE_OK).msg("版本发布成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("版本发布失败，发生异常").build();
		}
	}

	@Override
	public Restful deleteRelease(String projectPath, String repositoryName, String tagName) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
			GitUtil.tagDelete(git, tagName);
			Iterable<PushResult> pushResults = GitUtil.push(git, ":" + Constants.R_TAGS + tagName, true, username,
					password);
			if (!MiscUtils.isPushSuccess(pushResults)) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("删除版本失败").build();
			}

			return Restful.builder().code(Restful.CODE_OK).msg("删除版本成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("删除版本失败，发生异常").build();
		}
	}

	@Override
	public Restful<List<ProjectReleaseDto>> getReleaseList(String projectPath, String repositoryName) {
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
		try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password);
				Repository repository = git.getRepository();
				RevWalk walk = new RevWalk(repository);) {
			List<Ref> tagList = GitUtil.tagList(git);
			List<ProjectReleaseDto> dataList = new ArrayList<>();
			for (Ref ref : tagList) {
				ProjectReleaseDto projectReleaseDto = new ProjectReleaseDto();

				ObjectId tagId = ref.getObjectId();
				projectReleaseDto.setTagId(tagId.getName());
				// tag指向的提交
				RevCommit revCommit = repository.parseCommit(tagId);

				ObjectId revCommitId = revCommit.getId();
				projectReleaseDto.setCommitId(revCommit.getId().getName());
				// 两者相等，代表是直接git tag v1形式生成的，通过接口生成的不会有这种情况
				if (tagId.compareTo(revCommitId) == 0) {
					projectReleaseDto.setTagName(ref.getName().replace(Constants.R_TAGS, ""));
					dataList.add(projectReleaseDto);
					continue;
				}
				// 所在提交信息，可在查看详情时加入
				// Commit commit = MiscUtils.convertRevCommitToCommit(revCommit);
				// 获取tag相关信息
				RevTag tag = walk.parseTag(tagId);
				String fullMessage = tag.getFullMessage();
				
				projectReleaseDto.setTagName(tag.getTagName());
				// projectReleaseDto.setDate(commit.getDate());
				
				// fullMessage中包括用户账号与实际的tag信息
				String[] message = fullMessage.split(CodeConstants.SEPERATOR);
				// 原有信息，接口正常生成的不会有这种情况
				if (message.length == 1) {
					projectReleaseDto.setDescription(message[0]);
				} else {
					// TODO 这个信息可以换为json格式
					projectReleaseDto.getAuthor().setAccount(message[0]);
					projectReleaseDto.setDescription(message[1]);
					projectReleaseDto.setDate(Long.parseLong(message[2]));
				}
				dataList.add(projectReleaseDto);
			}
			return Restful.<List<ProjectReleaseDto>>builder().code(Restful.CODE_OK).data(dataList).msg("获取tag列表成功")
					.build();
		} catch (GitAPIException | IOException e) {
			log.error(e.getMessage(), e);
			return Restful.<List<ProjectReleaseDto>>builder().code(Restful.CODE_ERROR).msg("获取tag列表失败，发生异常").build();
		}
	}
}
