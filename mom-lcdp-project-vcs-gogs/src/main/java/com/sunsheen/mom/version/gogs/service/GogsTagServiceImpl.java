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
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffEntry.ChangeType;
import org.eclipse.jgit.errors.RevisionSyntaxException;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.transport.PushResult;
import org.springframework.stereotype.Service;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.PackageDeclaration;
import com.github.javaparser.ast.body.AnnotationDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.constants.ExtConstants;
import com.sunsheen.mom.version.common.constants.MavenDirectoryConstants;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MavenUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import cn.hutool.core.collection.CollUtil;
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
			Iterable<PushResult> pushResults = GitUtil.push(git, ":" + tagName, false, tagName, localPath);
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
	public Restful exportIncrementalPackage(String account, String repository, String name, String oldCommit,
			String newCommit) {
		// 为啥不直接替换jar包
		String localPath = gogs.getBaseLocalPath() + account + File.separator + repository;
		try (Git git = GitUtil.getGit(localPath, MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository))) {
			// 获取差别路径
			List<DiffEntry> diffEntries = GitUtil.diffCommit(git, oldCommit, newCommit);
			Set<String> exportPath = new HashSet<>();
			Set<String> deletePath = new HashSet<>();
			for (DiffEntry diffEntry : diffEntries) {
				if (diffEntry.getChangeType() != ChangeType.DELETE) {
					exportPath.add(diffEntry.getNewPath());
				} else {
					deletePath.add(diffEntry.getOldPath());
				}
			}
			// 确定delete中的值
			for (Iterator<String> iterator = deletePath.iterator(); iterator.hasNext();) {
				String path = iterator.next();
				if (exportPath.contains(path)) {
					deletePath.remove(path);
				}
			}
			if (CollUtil.isEmpty(exportPath) && CollUtil.isEmpty(deletePath)) {
				return Restful.builder().code(Restful.CODE_OK).msg("暂无增量包，无需导出").build();
			}

			String dstFilePath = export(git, account, repository, name, newCommit);
			// 解压缩
			ZipUtil.unzip(dstFilePath);
			// 将被删除的类设为空值
			for (String path : deletePath) {
				if (path.endsWith(ExtConstants.JAVA_FILE_EXT)) {
					String actualFilePath = dstFilePath.replace(ExtConstants.ZIP_FILE_EXT, "") + File.separator + path;
					FileUtil.touch(actualFilePath);
					FileUtil.writeUtf8Lines(convertJavaString(path, git, oldCommit, account, repository),
							actualFilePath);
				}
			}
			String mavenPomParent = dstFilePath.replace(ExtConstants.ZIP_FILE_EXT, "");
			boolean isExecuteSuccess = MavenUtil.command(mavenPomParent, null, MavenDirectoryConstants.PACKAGE);
			if (!isExecuteSuccess) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("增量包导出失败").build();
			}

			String targetPath = mavenPomParent + File.separator + MavenDirectoryConstants.TARGET;
			File targetDirectory = FileUtil.mkdir(targetPath);
			File[] jarFiles = targetDirectory.listFiles((dir, fileName) -> fileName.contains(FileUtil.JAR_FILE_EXT));
			if (jarFiles == null || jarFiles.length != 1) {
				return Restful.builder().code(Restful.CODE_ERROR).msg("增量包导出失败").build();
			}
			File jarFile = jarFiles[0];
			FileUtil.rename(jarFile, name, true, false);

			return Restful.builder().code(Restful.CODE_OK).msg("增量包导出成功").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("导出增量包失败，发生异常").build();
		}
	}

	/**
	 * 导出zip包
	 * 
	 * @param git
	 * @param account
	 * @param repository
	 * @param name
	 * @param newCommit
	 * @return
	 * @throws RevisionSyntaxException
	 * @throws IOException
	 * @throws GitAPIException
	 */
	private String export(Git git, String account, String repository, String name, String newCommit)
			throws RevisionSyntaxException, IOException, GitAPIException {
		try (OutputStream outputStream = GitUtil.archive(git, name, newCommit);
				ByteArrayOutputStream byteArrayOutputStream = (ByteArrayOutputStream) outputStream;) {
			byte[] data = byteArrayOutputStream.toByteArray();
			String dstFileBasePath = MiscUtils.getLocalTmpPath(gogs.getBaseLocalPath() + account, repository)
					+ File.separator + name;
			String dstFilePath = dstFileBasePath + ExtConstants.ZIP_FILE_EXT;
			FileUtil.del(dstFileBasePath);
			FileUtil.del(dstFilePath);
			FileUtil.writeBytes(data, dstFilePath);
			return dstFilePath;
		}
	}

	/**
	 * 组装被删除的类，内容为空
	 * 
	 * @param path
	 * @param git
	 * @param oldCommit
	 * @param account
	 * @param repository
	 * @return
	 * @throws RevisionSyntaxException
	 * @throws IOException
	 * @throws GitAPIException
	 */
	private List<String> convertJavaString(String path, Git git, String oldCommit, String account, String repository)
			throws RevisionSyntaxException, IOException, GitAPIException {
		List<String> result = new ArrayList<>();
		// 删除的路径由jgit给出，以/分隔
		int index = path.lastIndexOf("/");
		String fileName = path;
		if (index != -1) {
			// 去除文件系统
			fileName = fileName.substring(index + 1);
		}
		fileName = fileName.replace(ExtConstants.JAVA_FILE_EXT, "");
		try (OutputStream outputStream = GitUtil.archive(git, fileName, oldCommit, path);
				ByteArrayOutputStream byteArrayOutputStream = (ByteArrayOutputStream) outputStream;) {
			byte[] data = byteArrayOutputStream.toByteArray();
			String dstBaseFilePath = MiscUtils.getLocalTmpPath(gogs.getBaseLocalPath() + account, repository)
					+ File.separator + fileName;
			String dstFilePath = dstBaseFilePath + ExtConstants.ZIP_FILE_EXT;
			FileUtil.del(dstBaseFilePath);
			FileUtil.del(dstFilePath);
			FileUtil.writeBytes(data, dstFilePath);
			ZipUtil.unzip(FileUtil.file(dstFilePath));
			File oldFile = FileUtil.file(dstBaseFilePath + File.separator + path);
			String fileType = null;

			CompilationUnit compilationUnit = StaticJavaParser.parse(oldFile);
			Optional<PackageDeclaration> packageDeclarartionOptional = compilationUnit.getPackageDeclaration();
			if (packageDeclarartionOptional.isPresent()) {
				result.add("package " + packageDeclarartionOptional.get().getNameAsString() + ";");
			}
			// 获取顶级类型声明
			TypeDeclaration<?> typeDeclaration = compilationUnit.getType(0);
			// 判断类型
			if (typeDeclaration instanceof ClassOrInterfaceDeclaration) {
				if (((ClassOrInterfaceDeclaration) typeDeclaration).isInterface()) {
					fileType = "interface";
				} else {
					fileType = "class";
				}
			} else if (typeDeclaration instanceof EnumDeclaration) {
				fileType = "enum";
			} else if (typeDeclaration instanceof AnnotationDeclaration) {
				fileType = "@interface";
			} else {
				fileType = "class";
			}
			Object[] modifers = typeDeclaration.getModifiers().toArray();
			StringBuilder classDefine = new StringBuilder();
			for (Object modifier : modifers) {
				classDefine.append(modifier.toString() + " ");
			}
			classDefine.append(fileType + " ").append(fileName + " {}");
			result.add(classDefine.toString());
		}

		return result;
	}

}
