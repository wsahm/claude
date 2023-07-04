/**
 * 
 */
package com.sunsheen.mom.version.svn.utils;

import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.SVNURL;
import org.tmatesoft.svn.core.wc.SVNClientManager;
import org.tmatesoft.svn.core.wc.SVNCommitClient;
import org.tmatesoft.svn.core.wc.SVNCopyClient;
import org.tmatesoft.svn.core.wc.SVNCopySource;
import org.tmatesoft.svn.core.wc.SVNRevision;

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
	 * 创建分支，相当于svn copy命令，当目标地址存在时，会将源地址目录拷贝过去
	 * 
	 * @param srcUrl    源地址
	 * @param dstUrl    目标地址
	 * @param commitMsg 提交信息
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo createBranch(String srcUrl, String dstUrl, String commitMsg) throws SVNException {
		return createBranch(srcUrl, dstUrl, commitMsg, SVNRevision.HEAD, SVNRevision.HEAD);
	}

	/**
	 * 创建分支，相当于svn copy命令
	 * 
	 * @param srcUrl        源地址
	 * @param dstUrl        目标地址
	 * @param commitMsg     提交信息
	 * @param beginRevision 开始版本
	 * @param endRevision   结束版本
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo createBranch(String srcUrl, String dstUrl, String commitMsg, SVNRevision beginRevision,
			SVNRevision endRevision) throws SVNException {
		SVNURL srcSvnUrl = SVNURL.parseURIEncoded(srcUrl);
		SVNURL dstSvnUrl = SVNURL.parseURIEncoded(dstUrl);

		SVNCopyClient copyClient = SVNClientManager.newInstance().getCopyClient();
		return copyClient.doCopy(new SVNCopySource[] { new SVNCopySource(beginRevision, endRevision, srcSvnUrl) },
				dstSvnUrl, false, false, false, commitMsg, null);
	}

	/**
	 * 删除分支
	 * 
	 * @param url
	 * @param commitMsg
	 * @return
	 * @throws SVNException
	 */
	public static SVNCommitInfo deleteBranch(String url, String commitMsg) throws SVNException {
		SVNCommitClient commitClient = SVNClientManager.newInstance().getCommitClient();
		SVNURL svnUrl = SVNURL.parseURIEncoded(url);

		return commitClient.doDelete(new SVNURL[] { svnUrl }, commitMsg);
	}
}
