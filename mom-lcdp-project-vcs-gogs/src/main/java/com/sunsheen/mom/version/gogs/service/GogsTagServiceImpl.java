/**
 * 
 */
package com.sunsheen.mom.version.gogs.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffEntry.ChangeType;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.transport.PushResult;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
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
	public Restful createRelease(String account, String repository, String tagName, String commitId,
			String tagMessage) {
		String localPath = gogs.getBaseLocalPath() + account + File.separator + repository;
		if (!FileUtil.exist(localPath)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("您尚未拉取工程，暂无法发布版本").build();
		}

		try (Git git = GitUtil.getGit(localPath, MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository));) {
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
	public Restful getReleaseList(String account, String repository, String tagName) {
		// 可以调用gogs api获取，这里采用从git本地仓库获取
		String localTmpPath = MiscUtils.getLocalTmpPath(gogs.getBaseLocalPath() + account, repository);
		String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository);
		try (Git git = GitUtil.cloneRepository(localTmpPath, remoteUrl, username, password)) {
			List<Ref> tagList = GitUtil.tagList(git);
			List<String> dataList = new ArrayList<>();
			for (Ref ref : tagList) {
				dataList.add(ref.getName());
			}
			return Restful.builder().code(Restful.CODE_OK).data(dataList).msg("获取tag列表成功").build();
		} catch (GitAPIException | IOException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("获取tag列表失败，发生异常").build();
		}
	}

	@Override
	public Restful deleteRelease(String account, String repository, String tagName) {
		String localPath = gogs.getBaseLocalPath() + account + File.separator + repository;
		try (Git git = GitUtil.getGit(localPath, MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository))) {
			GitUtil.tagDelete(git, tagName);
			Iterable<PushResult> pushResults = GitUtil.push(git, ":"+tagName, false, tagName, localPath);
			if (!MiscUtils.isPushSuccess(pushResults)) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("删除版本失败").build();
			}
			
			return Restful.builder().code(Restful.CODE_ERROR).msg("删除版本成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("删除版本失败，发生异常").build();
		}
	}

	@Override
	public Restful exportIncrementalPackage(String account, String repository, String name, String oldCommit, String newCommit) {
		String localPath = gogs.getBaseLocalPath() + account + File.separator + repository;
		try (Git git = GitUtil.getGit(localPath, MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository))) {
			// 获取差别路径 
			List<DiffEntry> diffEntries = GitUtil.diffCommit(git, oldCommit, newCommit);
			Set<String> exportPath = new HashSet<>();
			for (DiffEntry diffEntry : diffEntries) {
				if (diffEntry.getChangeType() != ChangeType.DELETE) {
					exportPath.add(diffEntry.getNewPath());
				}
			}
			// 差别导出
			String[] paths = new String[exportPath.size()];
			paths = exportPath.toArray(paths);
			try (OutputStream outputStream = GitUtil.archive(git, name, newCommit, paths);
					ByteArrayOutputStream byteArrayOutputStream = (ByteArrayOutputStream) outputStream;) {
				byte[] data = byteArrayOutputStream.toByteArray();
				String dstFilePath = MiscUtils.getLocalTmpPath(gogs.getBaseLocalPath() + account, repository) + File.separator + name+".zip";
				FileUtil.del(dstFilePath);
				FileUtil.writeBytes(data, dstFilePath);
			}
			// 没有pom.xml增加pom.xml并打包成jar
			
			return Restful.builder().code(Restful.CODE_OK ).msg("增量包导出成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("导出增量包失败，发生异常").build();
		}
	}

}
