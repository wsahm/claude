/**
 * 
 */
package com.sunsheen.mom.version.gogs.utils;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.ListBranchCommand;
import org.eclipse.jgit.api.ListBranchCommand.ListMode;
import org.eclipse.jgit.api.MergeCommand;
import org.eclipse.jgit.api.MergeResult;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.ResetCommand.ResetType;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.errors.RevisionSyntaxException;
import org.eclipse.jgit.lib.AnyObjectId;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Date 2023年5月30日
 * @Type GogsUtil git操作工具类，通用，支持多种git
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
	 * config配置文件user标签
	 */
	private static final String USER = "user";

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
		config.setString("credential", null, "helper", "store");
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
	 * 添加所有 add *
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
	public static void commit(Git git, String message) throws GitAPIException {
		git.commit().setMessage(message).call();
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

	public static PullResult pull(Git git)  throws GitAPIException {
		return git.pull().call();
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
		// 相当于git push origin
		// master:refs/heads/dev。refs/heads/可以去掉，master表示本地分支也可以为refs/heads/master
		return git.push().setRefSpecs(new RefSpec(localBranch + ":" + Constants.R_HEADS + branchName)).setForce(isForce)
				.setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password)).call();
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
		return git.push().setRemote(Constants.DEFAULT_REMOTE_NAME)
				.setRefSpecs(new RefSpec().setSource(null).setDestination(Constants.R_HEADS + branchName))
				.setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password)).call();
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
	public static void revertLocalBranch(Git git, String branchName) throws GitAPIException {
		ObjectId objectId = GitUtil.getLocalBranchCommit(git, branchName);

		revertLocalBranch(git, objectId, branchName);
	}

	/**
	 * revert命令
	 * 
	 * @param git
	 * @param objectId
	 * @param branchName
	 * @throws GitAPIException
	 */
	public static void revertLocalBranch(Git git, AnyObjectId objectId, String branchName) throws GitAPIException {
		// 切换到需要回滚的分支
		checkout(git, branchName);
		git.revert().include(objectId).call();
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
	 * 冲突文件列表
	 * @param git
	 */
	public static List<DiffEntry> getConflictFiles(Git git) throws GitAPIException{
		
		return git.diff().setCached(false).call();
	}
}
