/**
 *
 */
package com.sunsheen.mom.version.gogs.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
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
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffEntry.ChangeType;
import org.eclipse.jgit.errors.RevisionSyntaxException;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.transport.PushResult;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;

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
    public Restful createRelease(String projectPath, String repositoryName, String tagName, String commitId, String tagMessage) {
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
            Iterable<PushResult> pushResults = GitUtil.push(git, ":" + tagName, false, tagName, projectPath);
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
    public Restful getReleaseList(String projectPath, String repositoryName) {
        // 可以调用gogs api获取，这里采用从git本地仓库获取
        String remoteUrl = MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseGogsUrl(), username, repositoryName);
        try (Git git = GitUtil.getGit(projectPath, remoteUrl, username, password)) {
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
}
