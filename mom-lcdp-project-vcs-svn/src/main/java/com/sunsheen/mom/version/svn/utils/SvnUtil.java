/**
 * 
 */
package com.sunsheen.mom.version.svn.utils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.tmatesoft.svn.core.ISVNLogEntryHandler;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNDepth;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.SVNLogEntry;
import org.tmatesoft.svn.core.SVNURL;
import org.tmatesoft.svn.core.auth.ISVNAuthenticationManager;
import org.tmatesoft.svn.core.wc.ISVNStatusHandler;
import org.tmatesoft.svn.core.wc.SVNClientManager;
import org.tmatesoft.svn.core.wc.SVNCommitClient;
import org.tmatesoft.svn.core.wc.SVNConflictChoice;
import org.tmatesoft.svn.core.wc.SVNCopyClient;
import org.tmatesoft.svn.core.wc.SVNCopySource;
import org.tmatesoft.svn.core.wc.SVNDiffClient;
import org.tmatesoft.svn.core.wc.SVNRevision;
import org.tmatesoft.svn.core.wc.SVNRevisionRange;
import org.tmatesoft.svn.core.wc.SVNStatus;
import org.tmatesoft.svn.core.wc.SVNUpdateClient;
import org.tmatesoft.svn.core.wc.SVNWCUtil;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;

/**
 * svn操作
 * 
 * @author zhengfan
 * @Date 2023年7月4日
 * @Type SvnUtil
 */
public class SvnUtil {
	private SvnUtil() {
		throw new IllegalArgumentException("该类不能被实例化");
	}

	/**
	 * 获取svn客户端, 若直接newInstance获取则是该工作区下的.svn获取的，当用户名密码更新时，其需要重新update方可保存新认证信息
	 * 
	 * @param username
	 * @param password
	 * @return
	 */
	public static SVNClientManager getSvnClient(String username, String password) {
		if (CharSequenceUtil.isEmpty(username) || CharSequenceUtil.isEmpty(password)) {
			return SVNClientManager.newInstance();
		}
		ISVNAuthenticationManager authManager = SVNWCUtil.createDefaultAuthenticationManager(username,
				password.toCharArray());
		return SVNClientManager.newInstance(SVNWCUtil.createDefaultOptions(true), authManager);
	}

	/**
	 * checkout 最新版本
	 * 
	 * @param url
	 * @param localPath
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static long checkout(String url, String localPath, String username, String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			SVNURL svnUrl = SVNURL.parseURIEncoded(url);
			// 执行checkout操作
			SVNUpdateClient updateClient = clientManager.getUpdateClient();
			return updateClient.doCheckout(svnUrl, new File(localPath), SVNRevision.HEAD, SVNRevision.HEAD,
					SVNDepth.INFINITY, false);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * add 本地操作不需要用户名密码
	 * 
	 * @param path
	 * @see {@link #add(File, String, String)}
	 * @throws SVNException
	 */
	public static void add(String path) throws SVNException {
		add(FileUtil.mkdir(path));
	}

	/**
	 * add 本地操作，不需要用户名密码
	 * 
	 * @param path
	 * @see {@link #add(File, String, String)}
	 * @throws SVNException
	 */
	public static void add(File path) throws SVNException {
		add(path, null, null);
	}

	/**
	 * add
	 * 
	 * @param path     文件路径
	 * @param username 用户名
	 * @param password 密码
	 * @throws SVNException
	 */
	public static void add(File path, String username, String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			clientManager.getWCClient().doAdd(path, false, false, false, SVNDepth.INFINITY, false, false);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * commit
	 * 
	 * @see {@link #commit(File, String, String, String)}
	 * 
	 * @param path
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static SVNCommitInfo commit(String path, String username, String password) throws SVNException {
		return commit(FileUtil.mkdir(path), username, password);
	}

	/**
	 * commit
	 * 
	 * @see {@link #commit(File, String, String, String)}
	 * 
	 * @param path
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static SVNCommitInfo commit(File path, String username, String password) throws SVNException {
		return commit(path, "提交资源至远程地址", username, password);
	}

	/**
	 * commit
	 * 
	 * @see {@link #commit(File, String, String, String)}
	 * 
	 * @param path
	 * @param commitMessage
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static SVNCommitInfo commit(String path, String commitMessage, String username, String password)
			throws SVNException {
		return commit(FileUtil.mkdir(path), commitMessage, username, password);
	}

	/**
	 * commit 需要首先checkout
	 * 
	 * @param path
	 * @param commitMessage
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static SVNCommitInfo commit(File path, String commitMessage, String username, String password)
			throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			return clientManager.getCommitClient().doCommit(new File[] { path }, true, commitMessage, null, null, true,
					false, SVNDepth.INFINITY);
		} finally {
			clientManager.dispose();
		}
	}

	/**
	 * 创建分支与tag，相当于svn copy命令，当目标地址存在时，会将源地址目录拷贝过去 本地用户名密码正确时可用
	 * 
	 * @param srcUrl    源地址
	 * @param dstUrl    目标地址
	 * @param commitMsg 提交信息
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo copy(String srcUrl, String dstUrl, String commitMsg) throws SVNException {
		return copy(srcUrl, dstUrl, commitMsg, SVNRevision.HEAD, SVNRevision.HEAD);
	}

	/**
	 * 创建分支，相当于svn copy命令。 本地用户名密码正确时可用
	 * 
	 * @param srcUrl        源地址
	 * @param dstUrl        目标地址
	 * @param commitMsg     提交信息
	 * @param beginRevision 开始版本
	 * @param endRevision   结束版本
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo copy(String srcUrl, String dstUrl, String commitMsg, SVNRevision beginRevision,
			SVNRevision endRevision) throws SVNException {
		return copy(srcUrl, dstUrl, commitMsg, beginRevision, endRevision, null, null);
	}

	/**
	 * copy
	 * 
	 * @param srcUrl
	 * @param dstUrl
	 * @param commitMsg
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo copy(String srcUrl, String dstUrl, String commitMsg, String username, String password)
			throws SVNException {
		return copy(srcUrl, dstUrl, commitMsg, SVNRevision.HEAD, SVNRevision.HEAD, username, password);
	}

	/**
	 * 创建分支，相当于svn copy命令
	 * 
	 * @param srcUrl        源地址
	 * @param dstUrl        目标地址
	 * @param commitMsg     提交信息
	 * @param beginRevision 开始版本
	 * @param endRevision   结束版本
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo copy(String srcUrl, String dstUrl, String commitMsg, SVNRevision beginRevision,
			SVNRevision endRevision, String username, String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			SVNURL srcSvnUrl = SVNURL.parseURIEncoded(srcUrl);
			SVNURL dstSvnUrl = SVNURL.parseURIEncoded(dstUrl);
			SVNCopyClient copyClient = clientManager.getCopyClient();

			return copyClient.doCopy(new SVNCopySource[] { new SVNCopySource(beginRevision, endRevision, srcSvnUrl) },
					dstSvnUrl, false, false, false, commitMsg, null);
		} finally {
			clientManager.dispose();
		}
	}

	/**
	 * 删除分支。 本地用户名密码正确时可用
	 * 
	 * @param url
	 * @param commitMsg
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo delete(String url, String commitMsg) throws SVNException {
		return delete(url, commitMsg, null, null);
	}

	/**
	 * 删除分支
	 * 
	 * @param url
	 * @param commitMsg
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo delete(String url, String commitMsg, String username, String password)
			throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			SVNCommitClient commitClient = clientManager.getCommitClient();
			SVNURL svnUrl = SVNURL.parseURIEncoded(url);

			return commitClient.doDelete(new SVNURL[] { svnUrl }, commitMsg);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * 切换分支，使用默认客户端 用户名密码正确时可直接使用这个
	 * 
	 * @param path
	 * @param url
	 * @return
	 * @throws SVNException
	 */
	public static long switchBranch(String path, String url) throws SVNException {
		return switchBranch(path, url, null, null);
	}

	/**
	 * 切换分支
	 * 
	 * @param path     本地路径
	 * @param url      分支路径
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static long switchBranch(String path, String url, String username, String password) throws SVNException {
		return switchBranch(path, url, true, false, username, password);
	}

	/**
	 * 切换分支
	 * 
	 * @param path                         本地路径
	 * @param url                          分支地址
	 * @param allowUnversionedObstructions 是否允许存在未被版本控制的文件或目录，true为允许
	 * @param depthIsSticky                指示更新深度是否为粘性（sticky）的。如果设置为
	 *                                     true，则更新深度会被保存下来，并应用于后续操作；如果设置为
	 *                                     false，则更新深度仅适用于当前操作。
	 * @param username                     用户名
	 * @param password                     密码
	 * @return
	 * @throws SVNException
	 */
	public static long switchBranch(String path, String url, boolean allowUnversionedObstructions,
			boolean depthIsSticky, String username, String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			SVNURL svnUrl = SVNURL.parseURIEncoded(url);
			File file = new File(path);
			return clientManager.getUpdateClient().doSwitch(file, svnUrl, SVNRevision.HEAD, SVNRevision.HEAD,
					SVNDepth.INFINITY, allowUnversionedObstructions, depthIsSticky);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * 合并
	 * 
	 * @param srcUrl
	 * @param dstUrl
	 * @param workDirPath
	 * @param username
	 * @param password
	 * @throws SVNException
	 * 
	 * @deprecated 报空指针异常
	 */
	@Deprecated
	public static void mergeBranch(String srcUrl, String dstUrl, String workDirPath, String username, String password)
			throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			SVNURL sourceSvnUrl = SVNURL.parseURIEncoded(srcUrl);
			SVNURL targetSvnUrl = SVNURL.parseURIEncoded(dstUrl);
			File dstPath = FileUtil.mkdir(workDirPath);
			clientManager.getDiffClient().doMerge(sourceSvnUrl, SVNRevision.HEAD, targetSvnUrl, SVNRevision.HEAD,
					dstPath, SVNDepth.INFINITY, false, false, false, false);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * 合并分支最新版本到工作区
	 * 
	 * @param url
	 * @param workDirPath
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void mergeBranch(String url, String workDirPath, String username, String password)
			throws SVNException {
		mergeBranch(url, workDirPath, SVNRevision.HEAD, username, password);
	}

	/**
	 * 合并分支指定版本到工作区
	 * 
	 * @param url
	 * @param workDirPath
	 * @param revision    分支版本
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void mergeBranch(String url, String workDirPath, SVNRevision revision, String username,
			String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			SVNURL sourceSvnUrl = SVNURL.parseURIEncoded(url);
			File dstPath = FileUtil.mkdir(workDirPath);
			clientManager.getDiffClient().doMergeReIntegrate(sourceSvnUrl, revision, dstPath, false);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * 反向合并
	 * 
	 * @param url
	 * @param workDirPath
	 * @param revision
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void mergeReverseBranch(String url, String workDirPath, SVNRevision revision, String username,
			String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			SVNURL sourceSvnUrl = SVNURL.parseURIEncoded(url);
			File dstPath = FileUtil.mkdir(workDirPath);
			SVNRevisionRange rangeToMerge = new SVNRevisionRange(SVNRevision.HEAD, revision);
			Collection<SVNRevisionRange> ranges = Collections.singletonList(rangeToMerge);

			clientManager.getDiffClient().doMerge(sourceSvnUrl, revision, ranges, dstPath, SVNDepth.INFINITY, false,
					false, false, false);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * 回滚工作区（update to rivision）到最新
	 * 
	 * @param path     需要回滚的路径
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static long[] update(String path, String username, String password) throws SVNException {
		return update(path, SVNRevision.HEAD, username, password);
	}

	/**
	 * 回滚工作区到指定版本即update
	 * 
	 * @param path     回滚的本地路径
	 * @param revision 版本
	 * @param username 用户名
	 * @param password 密码
	 * @return 回滚后的版本号
	 * @throws SVNException
	 */
	public static long[] update(String path, long revision, String username, String password) throws SVNException {
		return update(path, SVNRevision.create(revision), username, password);
	}

	/**
	 * 回滚工作区至指定版本即update
	 * 
	 * @param path
	 * @param revision
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static long[] update(String path, SVNRevision revision, String username, String password)
			throws SVNException {
		File file = FileUtil.mkdir(path);
		return update(new File[] { file }, revision, username, password);
	}

	/**
	 * 回滚工作区至指定版本即update命令
	 * 
	 * @param path
	 * @param revision
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static long[] update(File[] path, SVNRevision revision, String username, String password)
			throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			return clientManager.getUpdateClient().doUpdate(path, revision, SVNDepth.INFINITY, true, false);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * revert命令，与用户名密码无关
	 * 
	 * @param path
	 * @throws SVNException
	 */
	public static void revert(String path) throws SVNException {
		revert(path, null, null);
	}

	/**
	 * revert
	 * 
	 * @param path
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void revert(String path, String username, String password) throws SVNException {
		File file = FileUtil.mkdir(path);
		// 不指定revert文件名列表，则根据路径与深度进行还原
		revert(new File[] { file }, SVNDepth.INFINITY, null, username, password);
	}

	/**
	 * revert
	 * 
	 * @param path
	 * @param depth
	 * @param changeLists 需要revert的文件名列表，不为空时在列表中才会revert
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void revert(File[] path, SVNDepth depth, Collection<String> changeLists, String username,
			String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			clientManager.getWCClient().doRevert(path, depth, changeLists);
		} finally {
			clientManager.dispose();
		}

	}

	/**
	 * diff 远程地址的不同版本
	 * 
	 * @param url
	 * @param prevision 老版本
	 * @param revision  新版本
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 * @throws IOException
	 */
	public static String diff(String url, SVNRevision prevision, SVNRevision revision, String username, String password)
			throws SVNException, IOException {
		SVNClientManager clientManager = getSvnClient(username, password);

		try (OutputStream result = new ByteArrayOutputStream()) {
			SVNURL svnUrl = SVNURL.parseURIEncoded(url);
			clientManager.getDiffClient().doDiff(svnUrl, SVNRevision.HEAD, prevision, revision, SVNDepth.INFINITY,
					false, result);

			return result.toString();
		} finally {
			clientManager.dispose();
		}
	}

	/**
	 * 比较单个文件的不同版本
	 * 
	 * @param path
	 * @param prevision
	 * @param revision
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 * @throws IOException
	 */
	public static String diff(File path, SVNRevision prevision, SVNRevision revision, String username, String password)
			throws SVNException, IOException {
		SVNClientManager clientManager = getSvnClient(username, password);

		try (OutputStream result = new ByteArrayOutputStream()) {

			clientManager.getDiffClient().doDiff(path, SVNRevision.HEAD, prevision, revision, SVNDepth.INFINITY, false,
					result, null);

			return result.toString();
		} finally {
			clientManager.dispose();
		}
	}

	/**
	 * diff 两个远程url之间
	 * 
	 * @param srcUrl
	 * @param srcRevision
	 * @param dstUrl
	 * @param dstRevision
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 * @throws IOException
	 */
	public static String diff(String srcUrl, SVNRevision srcRevision, String dstUrl, SVNRevision dstRevision,
			String username, String password) throws SVNException, IOException {
		return diff(SVNURL.parseURIEncoded(srcUrl), srcRevision, SVNURL.parseURIEncoded(dstUrl), dstRevision, username,
				password);
	}

	/**
	 * diff 两个远程url之间
	 * 
	 * @param srcsvnUrl
	 * @param srcRevision
	 * @param dstSvnUrl
	 * @param dstRevision
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 * @throws IOException
	 */
	public static String diff(SVNURL srcsvnUrl, SVNRevision srcRevision, SVNURL dstSvnUrl, SVNRevision dstRevision,
			String username, String password) throws SVNException, IOException {
		SVNClientManager clientManager = getSvnClient(username, password);

		try (OutputStream result = new ByteArrayOutputStream()) {
			clientManager.getDiffClient().doDiff(srcsvnUrl, srcRevision, dstSvnUrl, dstRevision, SVNDepth.INFINITY,
					false, result);

			return result.toString();
		} finally {
			clientManager.dispose();
		}
	}

	/**
	 * diff 功能与比较两个url相同
	 * 
	 * @param srcFilePath 源路径
	 * @param srcRevision 版本号
	 * @param dstFilePath 目标路径
	 * @param dstRevision 目标版本号
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 * @throws IOException
	 */
	public static String diff(File srcFilePath, SVNRevision srcRevision, File dstFilePath, SVNRevision dstRevision,
			String username, String password) throws SVNException, IOException {
		SVNClientManager clientManager = getSvnClient(username, password);

		try (OutputStream result = new ByteArrayOutputStream()) {
			SVNDiffClient diffClient = clientManager.getDiffClient();
			diffClient.setGitDiffFormat(true);
			diffClient.doDiff(srcFilePath, srcRevision, dstFilePath, dstRevision, SVNDepth.INFINITY, false, result,
					null);
			return result.toString();
		} finally {
			clientManager.dispose();
		}
	}

	/**
	 * status
	 * 
	 * @param path
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static List<SVNStatus> status(String path, String username, String password) throws SVNException {
		return status(path, null, username, password);
	}

	/**
	 * status
	 * 
	 * @param path
	 * @param changeLists
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static List<SVNStatus> status(String path, final Collection<String> changeLists, String username,
			String password) throws SVNException {
		return status(FileUtil.mkdir(path), SVNRevision.HEAD, SVNDepth.INFINITY, changeLists, username, password);
	}

	/**
	 * status
	 * 
	 * @param path
	 * @param changeLists
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static List<SVNStatus> status(File path, final Collection<String> changeLists, String username,
			String password) throws SVNException {
		return status(path, SVNRevision.HEAD, SVNDepth.INFINITY, changeLists, username, password);
	}

	/**
	 * status
	 * 
	 * @param path
	 * @param revision
	 * @param depth
	 * @param changeLists
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static List<SVNStatus> status(File path, SVNRevision revision, SVNDepth depth,
			final Collection<String> changeLists, String username, String password) throws SVNException {
		return status(path, revision, depth, false, false, false, false, changeLists, username, password);
	}

	/**
	 * status
	 * 
	 * @param path                   本地路径
	 * @param revision               版本
	 * @param depth                  深度
	 * @param remote                 是否获取远程状态
	 * @param reportAll              是否报告所有状态，包括未修改的项目。如果设置为 true，则所有项目都会报告状态；如果设置为
	 *                               false，则只报告与版本库不一致的项目。
	 * @param includeIgnored         指定是否包含被忽略的项目的状态。 .svnignore 文件
	 * @param collectParentExternals 指定是否收集父级目录的外部定义（svn external）
	 * @param changeLists            文件名列表，用于过滤，在其中才筛选
	 * @param username               用户名
	 * @param password               密码
	 * @throws SVNException
	 */
	public static List<SVNStatus> status(File path, SVNRevision revision, SVNDepth depth, boolean remote,
			boolean reportAll, boolean includeIgnored, boolean collectParentExternals,
			final Collection<String> changeLists, String username, String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			final List<SVNStatus> statusList = new ArrayList<>();
			// "status -> statusList.add(status)"
			ISVNStatusHandler handler = statusList::add;
			clientManager.getStatusClient().doStatus(path, revision, depth, remote, reportAll, includeIgnored,
					collectParentExternals, handler, changeLists);

			return statusList;
		} finally {
			clientManager.dispose();
		}
	}

	/**
	 * 以合并后的结果解决冲突
	 * 
	 * @see {@link #resolve(File, SVNDepth, SVNConflictChoice, String, String)}
	 * @param path
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void resolve(String path, String username, String password) throws SVNException {
		resolve(FileUtil.mkdir(path), SVNDepth.INFINITY, username, password);
	}

	/**
	 * 解决冲突
	 * 
	 * @see {@link #resolve(File, SVNDepth, SVNConflictChoice, String, String)}
	 * @param path
	 * @param conflictChoice
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void resolve(String path, SVNConflictChoice conflictChoice, String username, String password)
			throws SVNException {
		resolve(FileUtil.mkdir(path), SVNDepth.INFINITY, conflictChoice, username, password);
	}

	/**
	 * 以合并后的结果解决冲突
	 * 
	 * @see {@link #resolve(File, SVNDepth, SVNConflictChoice, String, String)}
	 * @param path
	 * @param depth
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void resolve(File path, SVNDepth depth, String username, String password) throws SVNException {
		resolve(path, depth, SVNConflictChoice.MERGED, username, password);
	}

	/**
	 * 冲突解决
	 * 
	 * @param path
	 * @param depth          深度
	 * @param conflictChoice 冲突选择
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static void resolve(File path, SVNDepth depth, SVNConflictChoice conflictChoice, String username,
			String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		try {
			// 默认解决内容、目录、属性的冲突
			clientManager.getWCClient().doResolve(path, depth, conflictChoice);
		} finally {
			clientManager.dispose();
		}
	}

	/**
	 * log
	 * 
	 * @param paths
	 * @param startRevision
	 * @param endRevision
	 * @param limit
	 * @param username
	 * @param password
	 * @throws SVNException
	 */
	public static List<SVNLogEntry> log(File[] paths, SVNRevision startRevision, SVNRevision endRevision, long limit,
			String username, String password) throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);
		List<SVNLogEntry> result = new ArrayList<>();
		try {
			ISVNLogEntryHandler handler = new ISVNLogEntryHandler() {
				@Override
				public void handleLogEntry(SVNLogEntry logEntry) throws SVNException {
					result.add(logEntry);
				}
			};
			clientManager.getLogClient().doLog(paths, startRevision, endRevision, false, false, limit, handler);
		} finally {
			clientManager.dispose();
		}
		return result;
	}

	/**
	 * 导出url到指定目录
	 * 
	 * @param url
	 * @param dstPath
	 * @param revision
	 * @param username
	 * @param password
	 * @return
	 * @throws SVNException
	 */
	public static long export(SVNURL url, File dstPath, long revision, String username, String password)
			throws SVNException {
		SVNClientManager clientManager = getSvnClient(username, password);

		try {
			SVNRevision svnRevision = SVNRevision.create(revision);
			// pegRevision会覆盖其他参数，diff中也一样
			// eolStyle为换行符风格，null表示不变
			return clientManager.getUpdateClient().doExport(url, dstPath, svnRevision, svnRevision, null, true,
					SVNDepth.INFINITY);
		} finally {
			clientManager.dispose();
		}
	}
}
