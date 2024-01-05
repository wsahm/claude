/**
 *
 */
package com.sunsheen.mom.version.gogs.utils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.eclipse.jgit.api.*;
import org.eclipse.jgit.api.ListBranchCommand.ListMode;
import org.eclipse.jgit.api.ResetCommand.ResetType;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.archive.ZipFormat;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.errors.NoWorkTreeException;
import org.eclipse.jgit.errors.RevisionSyntaxException;
import org.eclipse.jgit.lib.AbbreviatedObjectId;
import org.eclipse.jgit.lib.AnyObjectId;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.FileMode;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.ObjectLoader;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevObject;
import org.eclipse.jgit.revwalk.RevTree;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.eclipse.jgit.treewalk.AbstractTreeIterator;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;
import org.eclipse.jgit.treewalk.FileTreeIterator;
import org.eclipse.jgit.treewalk.TreeWalk;
import org.eclipse.jgit.treewalk.filter.PathFilter;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Date 2023年5月30日
 * @Type GogsUtil git操作工具类，通用，支持多种git-依赖hutool，jgit
 */
public class GitUtil {
    private GitUtil() {
        throw new IllegalArgumentException("该类不能被实例化");
    }

    /**
     * 远程分支前缀
     */
    private static final String R_REMOTES_ORIGIN = Constants.R_REMOTES + Constants.DEFAULT_REMOTE_NAME + "/";
    /**
     * config配置文件remote标签
     */
    private static final String REMOTE = "remote";
    /**
     * config配置文件branch标签
     */
    private static final String BRANCH = "branch";
    /**
     * config配置文件credential标签
     */
    private static final String CREDENTIAL = "credential";
    /**
     * config配置文件user标签
     */
    private static final String USER = "user";
    /**
     * config配置文件core标签
     */
    private static final String CORE = "core";

    private static final String ARCHIVE_FORMAT = "zip";

    /**
     * 获取Git
     *
     * @param localPath
     * @param remoteUrl
     * @return
     * @throws IOException
     * @throws GitAPIException
     */
    public static Git getGit(String localPath, String remoteUrl) throws IOException, GitAPIException {
        return getGit(localPath, remoteUrl, null, null);
    }

    /**
     * 获取Git
     *
     * @param localPath
     * @param remoteUrl
     * @param username
     * @param password
     * @return
     * @throws IOException
     * @throws GitAPIException
     */
    public static Git getGit(String localPath, String remoteUrl, String username, String password)
            throws IOException, GitAPIException {
        String separator = File.separator;
        File parentFile = FileUtil.mkdir(localPath);
        File gitDir = new File(localPath + separator + Constants.DOT_GIT);
        // 本地不存在.git目录 init.git目录
        if (!gitDir.exists()) {
            Git.init().setDirectory(parentFile).call();
            // 不存在才设置config信息，节省性能
            storeConfig(gitDir, remoteUrl, username, password);
        }

        return Git.open(gitDir);
    }

    /**
     * 克隆仓库
     *
     * @param localPath
     * @param remoteUrl
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     * @throws IOException
     */
    public static Git cloneRepository(String localPath, String remoteUrl, String username, String password)
            throws GitAPIException, IOException {
        // 清空工程
        FileUtil.del(localPath);
        Git git = Git.cloneRepository().setDirectory(FileUtil.mkdir(localPath)).setURI(remoteUrl)
                .setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password)).call();
        storeConfig(FileUtil.mkdir(localPath + File.separator + Constants.DOT_GIT), remoteUrl, username, password);
        return git;
    }

    /**
     * 设置git config文件信息
     *
     * @param gitDir    git目录
     * @param remoteUrl 远程地址
     * @param username  用户名
     * @param password  密码
     * @throws IOException
     */
    private static void storeConfig(File gitDir, String remoteUrl, String username, String password)
            throws IOException {
        if (gitDir == null || !gitDir.exists()) {
            return;
        }
        Repository repository = new FileRepositoryBuilder().setGitDir(gitDir).build();
        StoredConfig config = repository.getConfig();
        // 指定凭据助手为默认方式，不指定也可，因为是默认，明文存储在配置文件
        config.setString(CREDENTIAL, null, "helper", "store");
        if (CharSequenceUtil.isNotEmpty(remoteUrl)) {
            config.setString(REMOTE, Constants.DEFAULT_REMOTE_NAME, "url", remoteUrl);
        }
        // fetch时，从source拉取到destination
        // 表示远程仓库的refs/heads目录下的所有引用(远程分支)都会写入到本地的refs/remotes/origin（本地远程分支）目录中
        // refs/remotes/为固定前缀，origin可以修改为其他名，但会有默认远程分支origin/*。修改为其他名fetch时，会在对应目录创建本地远程分支（远程分支的映射）
        config.setString(REMOTE, Constants.DEFAULT_REMOTE_NAME, "fetch", "+refs/heads/*:refs/remotes/origin/*");
        // 此行代码表示branch配置项下，本地master分支下有一个名为origin的远程仓库，
        // 若remote并未显式定义，则直接使用git bash时，git push（不加任何其他参数，就会读取配置文件内容）会报错
        // 在使用api操作git时，默认remote名为origin，除非使用setRemote修改remote值
        config.setString(BRANCH, Constants.MASTER, REMOTE, Constants.DEFAULT_REMOTE_NAME);
        config.setString(BRANCH, Constants.MASTER, "merge", Constants.R_HEADS + Constants.MASTER);
        if (CharSequenceUtil.isNotEmpty(username) && CharSequenceUtil.isNotEmpty(password)) {
            config.setString(USER, null, "name", username);
            config.setString(USER, null, "user", username);
            config.setString(USER, null, "password", password);
        }
        // 支持文件名中文显示 不会对编码大于0x80的字符进行转码
        config.setBoolean(CORE, null, "quotepath", false);

        config.save();
    }

    /**
     * 是否存在该分支，true为存在
     *
     * @param git
     * @param branch 分支名
     * @return
     * @throws IOException
     */
    public static boolean isExistBranch(Git git, String branch) throws IOException {
        Ref refToCheck = git.getRepository().findRef(branch);
        return refToCheck != null && refToCheck.getName().startsWith(Constants.R_HEADS);
    }

    /**
     * 能够识别修改与删除
     *
     * @param git
     * @throws GitAPIException
     */
    public static void addU(Git git) throws GitAPIException {
        git.add().addFilepattern(".").setUpdate(true).call();
    }

    /**
     * 指定路径下修改与删除
     *
     * @param git
     * @param filePattern
     * @throws GitAPIException
     */
    public static void addU(Git git, String filePattern) throws GitAPIException {
        git.add().addFilepattern(filePattern).setUpdate(true).call();
    }

    /**
     * 添加所有 add *，识别新增与修改
     *
     * @param git
     * @throws GitAPIException
     */
    public static void add(Git git) throws GitAPIException {
        add(git, ".");
    }

    /**
     * add命令
     *
     * @param git
     * @param filePattern
     * @throws GitAPIException
     */
    public static void add(Git git, String filePattern) throws GitAPIException {
        git.add().addFilepattern(filePattern).call();
    }

    /**
     * commit命令
     *
     * @param git
     */
    public static RevCommit commit(Git git, String message) throws GitAPIException {
        return git.commit().setMessage(message).call();
    }

    /**
     * 移除文件
     *
     * @param git
     * @param filePattern
     * @param isCached
     * @throws GitAPIException
     */
    public static void rm(Git git, String filePattern, boolean isCached) throws GitAPIException {
        git.rm().addFilepattern(filePattern).setCached(isCached).call();
    }

    /**
     * pull
     *
     * @param git
     * @return
     * @throws GitAPIException
     */
    public static PullResult pull(Git git) throws GitAPIException {
        return pull(git, null);
    }

    /**
     *
     * @param git
     * @param remoteBranchName 远程分支名，为空则根据配置文件
     * @return
     * @throws GitAPIException
     */
    public static PullResult pull(Git git, String remoteBranchName) throws GitAPIException {
        PullCommand pullCommand = git.pull();
        if (CharSequenceUtil.isNotEmpty(remoteBranchName)) {
            pullCommand.setRemoteBranchName(remoteBranchName);
        }
        return pullCommand.call();
    }

    /**
     * 推送 {@link #pushTag(Git, String, boolean, String, String)}
     *
     * @param git
     * @param tagName
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> pushTag(Git git, String tagName, String username, String password)
            throws GitAPIException {
        return pushTag(git, tagName, false, username, password);
    }

    /**
     * 推送tag
     *
     * @param git
     * @param tagName
     * @param isForce
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> pushTag(Git git, String tagName, boolean isForce, String username,
                                               String password) throws GitAPIException {
        // 相当于git push origin c:refs/tags/c。 refs/tags/ 可以不加
        return push(git, tagName + ":" + Constants.R_TAGS + tagName, isForce, username, password);
    }

    /**
     * push
     *
     * @param git
     * @param refSprc  推送表达式
     * @param isForce  是否强行推送
     * @param username 用户名
     * @param password 密码
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> push(Git git, String refSprc, boolean isForce, String username, String password)
            throws GitAPIException {
        return git.push().setRefSpecs(new RefSpec(refSprc)).setForce(isForce)
                .setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password)).call();
    }

    /**
     * push
     *
     * @param git
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> push(Git git, String username, String password) throws GitAPIException {
        PushCommand pushCommand = git.push().setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password));
        return pushCommand.call();
    }

    /**
     * 从默认分支推送
     *
     * @param git
     * @param branchName
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> push(Git git, String branchName, String username, String password)
            throws GitAPIException {
        return push(git, null, branchName, username, password);
    }

    /**
     * 从给定分支推送
     *
     * @param git
     * @param localBranch
     * @param branchName
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> push(Git git, String localBranch, String branchName, String username,
                                            String password) throws GitAPIException {
        return push(git, localBranch, branchName, false, username, password);
    }

    /**
     * 从给定分支推送，指定是否强制
     *
     * @param git
     * @param localBranch
     * @param branchName
     * @param isForce
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> push(Git git, String localBranch, String branchName, boolean isForce,
                                            String username, String password) throws GitAPIException {
        return createRemoteBranch(git, localBranch, branchName, isForce, username, password);
    }

    /**
     * 创建本地分支
     *
     * @param git
     * @param branchName
     * @throws GitAPIException
     */
    public static void createLocalBranch(Git git, String branchName) throws GitAPIException {
        createLocalBranch(git, branchName, false);
    }

    /**
     * 创建本地分支
     *
     * @param git
     * @param branchName
     * @param isForce    是否强行创建
     * @throws GitAPIException
     */
    public static void createLocalBranch(Git git, String branchName, boolean isForce) throws GitAPIException {
        git.branchCreate().setName(branchName).setForce(isForce).call();
    }

    /**
     * 删除本地分支
     *
     * @param git
     * @param branchName 分支名
     * @throws GitAPIException
     */
    public static void deleteLocalBranch(Git git, String branchName) throws GitAPIException {
        deleteLocalBranch(git, branchName, false);
    }

    /**
     * 删除本地分支，指定是否强制
     *
     * @param git
     * @param branchName
     * @param isForce
     * @throws GitAPIException
     */
    public static void deleteLocalBranch(Git git, String branchName, boolean isForce) throws GitAPIException {
        git.branchDelete().setBranchNames(branchName).setForce(isForce).call();
    }

    /**
     * 创建远程分支
     *
     * @param git
     * @param branchName
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> createRemoteBranch(Git git, String branchName, String username, String password)
            throws GitAPIException {
        return createRemoteBranch(git, null, branchName, username, password);
    }

    /**
     * 将本地分支推送到远程分支，远程分支不存在则创建
     *
     * @param git
     * @param localBranch
     * @param branchName
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> createRemoteBranch(Git git, String localBranch, String branchName,
                                                          String username, String password) throws GitAPIException {
        return createRemoteBranch(git, localBranch, branchName, false, username, password);
    }

    /**
     * 将本地分支推送到远程分支，远程分支不存在则创建,
     *
     * @param git
     * @param localBranch
     * @param branchName
     * @param isForce     是否强行推送
     * @param username
     * @param password
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> createRemoteBranch(Git git, String localBranch, String branchName,
                                                          boolean isForce, String username, String password) throws GitAPIException {
        if (CharSequenceUtil.isEmpty(localBranch)) {
            localBranch = Constants.MASTER;
        }
        // 相当于git push origin master:refs/heads/dev。
        // refs/heads/可以去掉，master表示本地分支也可以为refs/heads/master
        return push(git, localBranch + ":" + Constants.R_HEADS + branchName, isForce, username, password);
    }

    /**
     * 删除远程分支
     *
     * @param git
     * @param branchName
     * @return
     * @throws GitAPIException
     */
    public static Iterable<PushResult> deleteRemoteBranch(Git git, String branchName, String username, String password)
            throws GitAPIException {
        // 即git push origin :refs/heads/dev。 显式设置远程仓库，使用配置文件中的。 :xx相当于 null:xx
        return push(git, ":" + Constants.R_HEADS + branchName, false, username, password);
    }

    /**
     * 切换为默认分支master
     *
     * @param git
     * @throws GitAPIException
     */
    public static void checkout(Git git) throws GitAPIException {
        git.checkout().setName(Constants.MASTER).call();
    }

    /**
     * 切换为指定分支
     *
     * @param git
     * @param branchName
     * @throws GitAPIException
     */
    public static void checkout(Git git, String branchName) throws GitAPIException {
        git.checkout().setName(branchName).call();
    }

    /**
     *
     * @param git
     * @param branchName
     * @param isCreate   是否创建
     * @throws GitAPIException
     */
    public static void checkout(Git git, String branchName, boolean isCreate) throws GitAPIException {
        git.checkout().setName(branchName).setCreateBranch(isCreate).call();
    }

    /**
     * 合并分支
     *
     * @param git
     * @param sourceBranch
     * @param targetBranch
     * @throws RevisionSyntaxException
     * @throws GitAPIException
     * @throws IOException
     */
    public static MergeResult mergeLocalBranch(Git git, String sourceBranch, String targetBranch)
            throws RevisionSyntaxException, GitAPIException, IOException {
        if (!isExistBranch(git, sourceBranch)) {
            // 创建分支
            createLocalBranch(git, sourceBranch);
        }
        // 切换分支
        checkout(git, sourceBranch);

        return git.merge().include(git.getRepository().resolve(targetBranch)).setCommit(true)
                // 非快进模式，无论是否可以进行快进合并，都会执行非快进合并，即创建一个新的合并提交，将两个分支的修改合并起来。
                .setFastForward(MergeCommand.FastForwardMode.NO_FF)
                .setMessage("Merge " + targetBranch + " into current branch").call();
    }

    /**
     * 合并远程分支
     *
     * @param tmpPath
     * @param remoteUrl
     * @param username
     * @param password
     * @param sourceBranch 在哪个分支上合并
     * @param targetBranch 被合并地址
     * @throws GitAPIException
     * @throws IOException
     */
    public static void mergeRemoteBranch(String tmpPath, String remoteUrl, String username, String password,
                                         String sourceBranch, String targetBranch) throws GitAPIException, IOException {
        // 克隆仓库，放在临时目录
        Git git = cloneRepository(tmpPath, remoteUrl, username, password);
        // 合并本地分支
        mergeLocalBranch(git, sourceBranch, targetBranch);
        // 推送修改后的分支
        push(git, sourceBranch, sourceBranch, username, password);
        git.close();
    }

    /**
     * 回滚本地分支
     *
     * @param git
     * @param commitId
     * @throws GitAPIException
     */
    public static void rollbackLocalBranch(Git git, String commitId) throws GitAPIException {
        rollbackLocalBranch(git, commitId, ResetType.HARD);
    }

    /**
     * 回滚本地分支
     *
     * @param git
     * @param commitId
     * @param branch
     * @throws GitAPIException
     */
    public static void rollbackLocalBranch(Git git, String commitId, String branch) throws GitAPIException {
        rollbackLocalBranch(git, commitId, branch, ResetType.HARD);
    }

    /**
     * 回滚本地分支 默认master分支
     *
     * @param git
     * @param commitId
     * @param resetType 回滚类型
     * @throws GitAPIException
     */
    public static void rollbackLocalBranch(Git git, String commitId, ResetType resetType) throws GitAPIException {
        rollbackLocalBranch(git, commitId, Constants.MASTER, resetType);
    }

    /**
     * 回滚本地分支
     *
     * @param git
     * @param commitId
     * @param branchName
     * @param resetType
     * @throws GitAPIException
     */
    public static void rollbackLocalBranch(Git git, String commitId, String branchName, ResetType resetType)
            throws GitAPIException {
        if (CharSequenceUtil.isEmpty(commitId)) {
            commitId = Constants.HEAD;
        }
        // 切换到需要回滚的分支
        checkout(git, branchName);
        git.reset().setMode(resetType).setRef(commitId).call();
    }

    /**
     * revert命令 默认revert当前分支
     *
     * @param git
     * @param branchName
     * @throws GitAPIException
     */
    public static RevCommit revertLocalBranch(Git git, String branchName) throws GitAPIException {
        ObjectId objectId = GitUtil.getLocalBranchCommit(git, branchName);

        return revertLocalBranch(git, objectId, branchName);
    }

    /**
     * revert命令，会撤销指定提交内容，保留提交后内容，相当于与其前一提交进行合并
     *
     * @param git
     * @param commitId
     * @param branchName
     * @throws GitAPIException
     * @throws RevisionSyntaxException
     * @throws IOException
     */
    public static RevCommit revertLocalBranch(Git git, String commitId, String branchName)
            throws GitAPIException, RevisionSyntaxException, IOException {
        return revertLocalBranch(git, git.getRepository().resolve(commitId), branchName);
    }

    /**
     * revert命令
     *
     * @param git
     * @param objectId
     * @param branchName
     * @throws GitAPIException
     */
    public static RevCommit revertLocalBranch(Git git, AnyObjectId objectId, String branchName) throws GitAPIException {
        // 切换到需要回滚的分支
        checkout(git, branchName);
        return git.revert().include(objectId).call();
    }

    /**
     * 回滚远程分支，会删除该回滚后的提交 谨慎操作
     *
     * @param git
     * @param branchName 分支名
     * @param commitId
     * @param username
     * @param password
     * @throws GitAPIException
     */
    public static void rollbackRemoteBranch(Git git, String branchName, String commitId, String username,
                                            String password) throws GitAPIException {
        rollbackRemoteBranch(git, branchName, branchName, commitId, username, password);
    }

    /**
     * 回滚远程分支，会删除该回滚后的提交 谨慎操作
     *
     * @param git
     * @param localBranch  本地分支
     * @param remoteBranch 远程分支
     * @param commitId
     * @param username
     * @param password
     * @throws GitAPIException
     */
    public static void rollbackRemoteBranch(Git git, String localBranch, String remoteBranch, String commitId,
                                            String username, String password) throws GitAPIException {
        // 回滚本地分支到指定提交
        rollbackLocalBranch(git, commitId, localBranch, ResetType.HARD);
        // 强行推送
        push(git, localBranch, remoteBranch, true, username, password);
    }

    /**
     * 查看指定分支的日志
     *
     * @param git
     * @param branch
     * @return
     * @throws GitAPIException
     */
    public static Iterable<RevCommit> log(Git git, String branch) throws GitAPIException {
        checkout(git, branch);
        return git.log().call();
    }

    /**
     * 本地分支指向提交id
     *
     * @param git
     * @param branch
     * @return
     * @throws GitAPIException
     */
    public static String getLocalBranchCommitId(Git git, String branch) throws GitAPIException {
        ObjectId objectId = getBranchCommit(git, branch, false);
        return objectId != null ? objectId.getName() : null;
    }

    /**
     * 分支指向提交id
     *
     * @param git
     * @param branch
     * @param isRemote
     * @return
     * @throws GitAPIException
     */
    public static String getBranchCommitId(Git git, String branch, boolean isRemote) throws GitAPIException {
        ObjectId objectId = getBranchCommit(git, branch, isRemote);
        return objectId != null ? objectId.getName() : null;
    }

    /**
     * 分支指向提交
     *
     * @param git
     * @param branch
     * @return
     * @throws GitAPIException
     */
    public static ObjectId getLocalBranchCommit(Git git, String branch) throws GitAPIException {

        return getBranchCommit(git, branch, false);
    }

    /**
     * 获取分支指向提交
     *
     * @param git
     * @param branch
     * @param isRemote
     * @return
     * @throws GitAPIException
     */
    public static ObjectId getBranchCommit(Git git, String branch, boolean isRemote) throws GitAPIException {
        // setContains与String contains不同，当branch为master,其会识别为refs/heads/master
        // ".setContains(branch)"
        ListBranchCommand listBranchCommand = git.branchList();
        if (isRemote) {
            listBranchCommand.setListMode(ListMode.REMOTE);
        }

        List<Ref> branchList = listBranchCommand.call();
        for (Ref ref : branchList) {
            String regex = Constants.R_HEADS + "|" + R_REMOTES_ORIGIN;
            String refName = ref.getName().replaceAll(regex, "");
            if (refName.equals(branch)) {
                return ref.getObjectId();
            }
        }

        return null;
    }

    /**
     * 获取当前代码所在分支
     *
     * @param git
     * @return
     * @throws IOException
     */
    public static String currentBranch(Git git) throws IOException {
        return git.getRepository().getBranch();
    }

    /**
     * 分支列表，本地分支，形式为refs/heads/*
     *
     * @param git
     * @return
     * @throws GitAPIException
     */
    public static List<Ref> branchAll(Git git) throws GitAPIException {
        return git.branchList().call();
    }

    /**
     * 回滚指定目录或文件
     *
     * @param git
     * @param path
     * @throws GitAPIException
     */
    public static void rollBack(Git git, String path) throws GitAPIException {
        git.checkout().addPath(path).call();
    }

    /**
     * diff 查看工作区与暂存区差异
     *
     * @param git
     */
    public static List<DiffEntry> diff(Git git) throws GitAPIException {
        return diff(git, false);
    }

    /**
     * diff 工作区与暂存区指定路径
     *
     * @param git
     * @param path
     * @return
     * @throws GitAPIException
     */
    public static List<DiffEntry> diff(Git git, String path) throws GitAPIException {
        return diff(git, false, path);
    }

    /**
     * diff 工作区与暂存区或暂存区与最新提交
     *
     * @param git
     * @param isCached 是否查看暂存区与最新提交差异，true为查看
     * @return
     * @throws GitAPIException
     */
    public static List<DiffEntry> diff(Git git, boolean isCached) throws GitAPIException {
        return diff(git, isCached, "");
    }

    /**
     * diff命令 （工作区与暂存区或暂存区与最新提交）指定路径
     *
     * @param git
     * @param isCached
     * @param path
     * @return
     * @throws GitAPIException
     */
    public static List<DiffEntry> diff(Git git, boolean isCached, String path) throws GitAPIException {
        DiffCommand diffCommand = git.diff().setCached(isCached);
        if (CharSequenceUtil.isNotEmpty(path)) {
            diffCommand.setPathFilter(PathFilter.create(path));
        }

        return diffCommand.call();
    }

    /**
     * 工作区与最新提交
     *
     * @param git
     * @return
     * @throws GitAPIException
     * @throws IOException
     */
    public static List<DiffEntry> diffHead(Git git) throws GitAPIException, IOException {
        return diffHead(git, "");
    }

    /**
     * 工作区与最新提交，指定路径
     *
     * @param git
     * @param path
     * @return
     * @throws GitAPIException
     * @throws IOException
     */
    public static List<DiffEntry> diffHead(Git git, String path) throws GitAPIException, IOException {
        DiffCommand diffCommand = git.diff();
        Repository repository = git.getRepository();
        FileTreeIterator worTreeIterator = new FileTreeIterator(repository);
        RevCommit head = git.log().setMaxCount(1).call().iterator().next();
        diffCommand.setOldTree(getTreeIterator(repository, head));
        diffCommand.setNewTree(worTreeIterator);
        if (CharSequenceUtil.isNotEmpty(path)) {
            diffCommand.setPathFilter(PathFilter.create(path));
        }
        return diffCommand.call();
    }

    /**
     * 对比两个提交
     *
     * @param git
     * @param oldCommit
     * @param newCommit
     * @return
     * @throws GitAPIException
     * @throws IOException
     */
    public static List<DiffEntry> diffCommit(Git git, String oldCommit, String newCommit)
            throws GitAPIException, IOException {
        Repository repository = git.getRepository();
        return diffCommit(git, repository.resolve(oldCommit), repository.resolve(newCommit));
    }

    /**
     * 对比两个提交
     *
     * @param git
     * @param oldCommit
     * @param newCommit
     * @return
     * @throws GitAPIException
     * @throws IOException
     */
    public static List<DiffEntry> diffCommit(Git git, ObjectId oldCommit, ObjectId newCommit)
            throws GitAPIException, IOException {
        Repository repository = git.getRepository();
        return diffCommit(git, repository.parseCommit(oldCommit), repository.parseCommit(newCommit));
    }

    /**
     * 两个提交进行对比
     *
     * @param git
     * @param oldCommit
     * @param newCommit
     * @return
     * @throws GitAPIException
     * @throws IOException
     */
    public static List<DiffEntry> diffCommit(Git git, RevCommit oldCommit, RevCommit newCommit)
            throws GitAPIException, IOException {
        DiffCommand diffCommand = git.diff();
        Repository repository = git.getRepository();
        diffCommand.setOldTree(getTreeIterator(repository, oldCommit));
        diffCommand.setNewTree(getTreeIterator(repository, newCommit));

        return diffCommand.call();
    }

    /**
     * diff操作时的tree
     *
     * @param repository
     * @param commit
     * @return
     * @throws IOException
     */
    public static AbstractTreeIterator getTreeIterator(Repository repository, RevCommit commit) throws IOException {
        CanonicalTreeParser treeParser = new CanonicalTreeParser();
        try (ObjectReader objectReader = repository.newObjectReader()) {
            treeParser.reset(objectReader, commit.getTree().getId());
        }

        return treeParser;
    }

    /**
     * 将DiffEntry格式化输出，可获取差异详情，
     * 注意：被git管理的文件修改后未提交到暂存区时，由于其DiffEntry的newId在Repository中不存在，进行format时将报错
     * 手动修改的会报错，但拉取下的冲突文件也会，不过是.txt文件报错(jgit方式，手动git pull不会)
     *
     * @param git
     * @param diffEntry
     * @return
     * @throws IOException
     * @throws GitAPIException
     */
    public static String convertDiffEntry(Git git, DiffEntry diffEntry) throws IOException, GitAPIException {
        Repository repository = git.getRepository();
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             DiffFormatter diffFormatter = new DiffFormatter(outputStream)) {
            if (isExist(diffEntry, repository)) {
                diffFormatter.setRepository(repository);
                diffFormatter.format(diffEntry);
                // 获取修改的具体内容
                return outputStream.toString();
            }
            // newId不存在，就先add会分配newId。newId是根据文件hash值获取
            String path = diffEntry.getNewPath();
            add(git, path);
            diffFormatter.setRepository(repository);
            diffFormatter.format(diffEntry);
            rm(git, path, true);
            return outputStream.toString();
        }
    }

    /**
     * DiffEntry的newId是否存在于仓库中
     *
     * @param diffEntry
     * @param repository
     * @return
     * @throws IOException
     */
    public static boolean isExist(DiffEntry diffEntry, Repository repository) throws IOException {
        AbbreviatedObjectId objectId = diffEntry.getNewId();

        try (ObjectReader objectReader = repository.newObjectReader()) {
            return objectReader.has(objectId.toObjectId());
        }
    }

    /**
     * 获取仓库中处于冲突状态的文件
     *
     * @param git
     * @return
     * @throws NoWorkTreeException
     * @throws GitAPIException
     */
    public static List<String> getConflictFiles(Git git) throws NoWorkTreeException, GitAPIException {
        Status status = status(git);
        Set<String> conflictingFiles = status.getConflicting();

        return new ArrayList<>(conflictingFiles);
    }

    /**
     * 获取文件信息
     *
     * @param git
     * @param commit
     * @param isRecursive
     * @param path
     * @return
     * @throws IOException
     */
    public static List<String> getFile(Git git, RevCommit commit, boolean isRecursive, String path) throws IOException {
        Repository repository = git.getRepository();
        RevTree tree = commit.getTree();

        try (TreeWalk treeWalk = new TreeWalk(repository)) {
            treeWalk.addTree(tree);
            treeWalk.setRecursive(isRecursive);
            treeWalk.setFilter(PathFilter.create(path));
            if (isRecursive) {
                List<String> result = new ArrayList<>();
                while (treeWalk.next()) {
                    if (treeWalk.getFileMode() == FileMode.REGULAR_FILE) {
                        ObjectId fileId = treeWalk.getObjectId(0);
                        ObjectLoader loader = repository.open(fileId);
                        byte[] contentBytes = loader.getBytes();
                        String content = new String(contentBytes, StandardCharsets.UTF_8);
                        result.add(content);
                    }
                }
                return result;
            }
            if (treeWalk.next() && treeWalk.getFileMode() == FileMode.REGULAR_FILE) {
                ObjectId fileId = treeWalk.getObjectId(0);
                ObjectLoader loader = repository.open(fileId);
                byte[] contentBytes = loader.getBytes();

                return Collections.singletonList(new String(contentBytes, StandardCharsets.UTF_8));
            }
        }

        return Collections.emptyList();
    }

    /**
     * status
     *
     * @param git
     * @return
     * @throws GitAPIException
     */
    public static Status status(Git git) throws GitAPIException {
        return git.status().call();
    }

    /**
     * git stash命令
     *
     * @param git
     * @return
     * @throws GitAPIException
     */
    public static RevCommit createStash(Git git) throws GitAPIException {
        return git.stashCreate().call();
    }

    /**
     * git stash list命令 可将获取的RevCommit与其父提交比较实现类似于git stash show -p 的效果
     *
     * @param git
     * @return
     * @throws GitAPIException
     */
    public static Collection<RevCommit> getStashList(Git git) throws GitAPIException {
        return git.stashList().call();
    }

    /**
     * tag创建
     *
     * @param git
     * @param name
     * @return
     * @throws GitAPIException
     */
    public static Ref tag(Git git, String name) throws GitAPIException {
        return tag(git, name, false, "", null);
    }

    /**
     * tag创建
     *
     * @see {@link #tag(Git, String, boolean, String, RevObject)}
     * @param git
     * @param name
     * @param message
     * @param revObjectId
     * @return
     * @throws GitAPIException
     * @throws RevisionSyntaxException
     * @throws IOException
     */
    public static Ref tag(Git git, String name, String message, String revObjectId)
            throws GitAPIException, RevisionSyntaxException, IOException {
        Repository repository = git.getRepository();
        RevObject revObject = CharSequenceUtil.isEmpty(revObjectId) ? null
                : repository.parseCommit(repository.resolve(revObjectId));
        return tag(git, name, false, message, revObject);
    }

    /**
     * tag创建命令
     *
     * @param git
     * @param name          tag名
     * @param isForceUpdate 是否强行创建，可能会替换已有的
     * @param message       信息
     * @param revObject     指向的提交
     * @return
     * @throws GitAPIException
     */
    public static Ref tag(Git git, String name, boolean isForceUpdate, String message, RevObject revObject)
            throws GitAPIException {
        TagCommand tagCommand = git.tag();
        tagCommand.setName(name).setForceUpdate(isForceUpdate);
        if (CharSequenceUtil.isNotEmpty(message)) {
            tagCommand.setMessage(message);
        }
        if (revObject != null) {
            tagCommand.setObjectId(revObject);
        }
        return tagCommand.call();
    }

    /**
     * 删除tag
     *
     * @param git
     * @param tags
     * @return
     * @throws GitAPIException
     */
    public static List<String> tagDelete(Git git, String... tags) throws GitAPIException {
        return git.tagDelete().setTags(tags).call();
    }

    /**
     * tag list
     *
     * @param git
     * @return
     * @throws GitAPIException
     */
    public static List<Ref> tagList(Git git) throws GitAPIException {
        return git.tagList().call();
    }

    /**
     * archive 导出所有
     *
     * @param git
     * @param name
     * @param objectId
     * @return
     * @throws GitAPIException
     * @throws RevisionSyntaxException
     * @throws IOException
     */
    public static OutputStream archive(Git git, String name, String objectId)
            throws GitAPIException, RevisionSyntaxException, IOException {
        return archive(git, name, ARCHIVE_FORMAT, objectId, null);
    }

    /**
     * archive archive命令，paths为路径，为空导出objectId对应全部
     * {@link #archive(Git, String, String, ObjectId, String...)}
     *
     * @param git
     * @param name
     * @param format
     * @param objectId
     * @param paths    null导出全部，不可为""
     * @return
     * @throws GitAPIException
     * @throws RevisionSyntaxException
     * @throws IOException
     */
    public static OutputStream archive(Git git, String name, String objectId, String... paths)
            throws GitAPIException, RevisionSyntaxException, IOException {
        Repository repository = git.getRepository();
        RevCommit commit = repository.parseCommit(repository.resolve(objectId));
        return archive(git, name, ARCHIVE_FORMAT, commit, paths);
    }

    /**
     * 导出指定格式文件
     *
     * @param git
     * @param name     文件名，当输出流为FileOutputStream有用
     * @param format   没什么用的字段
     * @param objectId 导出提交Id
     * @param paths    该提交需要导出的内容,为空导出全部
     * @return 返回的ByteOutPutStream
     * @throws GitAPIException
     */
    public static OutputStream archive(Git git, String name, String format, ObjectId objectId, String... paths)
            throws GitAPIException {
        if (CharSequenceUtil.isEmpty(format)) {
            format = ARCHIVE_FORMAT;
        }
        // 注册格式
        ArchiveCommand.registerFormat(format, new ZipFormat());
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ArchiveCommand archiveCommand = git.archive();
            archiveCommand.setFilename(name).setFormat(format).setTree(objectId).setOutputStream(outputStream);
            if (paths != null && paths.length > 0) {
                archiveCommand.setPaths(paths);
            }
            archiveCommand.call();
            return outputStream;
        } finally {
            ArchiveCommand.unregisterFormat(format);
        }

    }
}
