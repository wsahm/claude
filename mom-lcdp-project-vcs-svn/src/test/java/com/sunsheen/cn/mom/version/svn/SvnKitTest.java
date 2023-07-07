package com.sunsheen.cn.mom.version.svn;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNDepth;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.SVNURL;
import org.tmatesoft.svn.core.auth.ISVNAuthenticationManager;
import org.tmatesoft.svn.core.io.SVNRepository;
import org.tmatesoft.svn.core.io.SVNRepositoryFactory;
import org.tmatesoft.svn.core.wc.SVNClientManager;
import org.tmatesoft.svn.core.wc.SVNCommitClient;
import org.tmatesoft.svn.core.wc.SVNCommitPacket;
import org.tmatesoft.svn.core.wc.SVNCopyClient;
import org.tmatesoft.svn.core.wc.SVNCopySource;
import org.tmatesoft.svn.core.wc.SVNRevision;
import org.tmatesoft.svn.core.wc.SVNStatus;
import org.tmatesoft.svn.core.wc.SVNUpdateClient;
import org.tmatesoft.svn.core.wc.SVNWCUtil;
import org.tmatesoft.svn.core.wc2.SvnTarget;

import com.sunsheen.mom.version.svn.utils.SvnUtil;
/**
 * 
 * @author wutengda
 * @Date 2023年6月
 * @Type SvnKitTest
 */
public class SvnKitTest {

	/**
	 * 用户名和密码
	 */
	private String username = "admin";
	private String password = "admin";
	// String base_url = "svn://172.18.195.101:3690";
	String base_localPath = "/Users/wu_tengda/Downloads/svn-test";
	String base_url = "https://zhengfan:8088/svn/demo";

	@Test
	public void pull() {
		//        String url = base_url + "/svn";
		//        String localPath = "/Users/wu_tengda/Downloads/svn-test/svn";
		String url = base_url + "/branches/test";
		String localPath = base_localPath+"/demo-trunk";
		SVNURL svnUrl;
		SVNClientManager clientManager;

		try {
			// 创建SVN库的URL
			svnUrl = SVNURL.parseURIEncoded(url);

			// 创建SVN客户端管理器，并设置用户身份认证信息
			ISVNAuthenticationManager authManager = SVNWCUtil.createDefaultAuthenticationManager(username, password);
			clientManager = SVNClientManager.newInstance(SVNWCUtil.createDefaultOptions(true), authManager);

			// 执行checkout操作
			SVNUpdateClient updateClient = clientManager.getUpdateClient();
			long revision = updateClient.doCheckout(svnUrl, new File(localPath), SVNRevision.HEAD, SVNRevision.HEAD,
					SVNDepth.INFINITY, false);

			// 列出本地目录中的文件
			listFiles(new File(localPath));

			System.out.println("Checkout完成，最新的修订版本号为: " + revision);
		} catch (SVNException e) {
			e.printStackTrace();
		}
	}

	@Test
	public void push() {
		// String url = base_url + "/svn";
		// String localPath = base_localPath + "/svn";
		String url = base_url + "/branches/test";
		String localPath = base_localPath + "/demo-trunk";
		String commitMessage = "Commit message";
		
		try {
			SVNRepository repository = SVNRepositoryFactory.create(SVNURL.parseURIEncoded(url));
			ISVNAuthenticationManager authManager = SVNWCUtil.createDefaultAuthenticationManager(username, password);
			repository.setAuthenticationManager(authManager);

			SVNClientManager clientManager = SVNClientManager.newInstance();
			SVNCommitClient commitClient = clientManager.getCommitClient();

			SVNCommitPacket commitPacket = commitClient.doCollectCommitItems(new File[] { new File(localPath) }, false,
					false, SVNDepth.INFINITY, null);

			SVNCommitInfo commitInfo = commitClient.doCommit(commitPacket, false, commitMessage);
			System.out.println(commitInfo.getErrorMessage());
			System.out.println("Commit successful! New revision: " + commitInfo.getNewRevision());
		} catch (SVNException e) {
			System.err.println("Commit failed: " + e.getMessage());
		}
	}

	/**
	 * 这个方法调用的是import
	 */
	@Test
	public void add() {
		String commitMessage = "Add file or directory";
		String url = "svn://172.18.195.101:3690/svn/dd1.txt";
		String localPath = "/Users/wu_tengda/Downloads/svn-test/svn/dd.txt";
		SVNClientManager clientManager = SVNClientManager.newInstance();
		try {
			SVNURL svnUrl = SVNURL.parseURIEncoded(url);
			ISVNAuthenticationManager authManager = SVNWCUtil.createDefaultAuthenticationManager(username, password);
			clientManager.setAuthenticationManager(authManager);
			File commitFile = new File(localPath);
			// 看注释,提交file时，svnUrl为远程仓库中的文件
			SVNCommitInfo commitInfo = clientManager.getCommitClient().doImport(commitFile, svnUrl, commitMessage, null,
					false, false, SVNDepth.INFINITY);
			if (commitInfo != null && commitInfo.getNewRevision() >= 0) {
				System.out.println("Add successful! New revision: " + commitInfo.getNewRevision());
			} else {
				System.out.println("Add failed.");
			}
		} catch (SVNException e) {
			System.err.println("Add failed: " + e.getMessage());
			e.printStackTrace();
		} finally {
			clientManager.dispose();
		}
	}

	@Test
	void testAdd() {
		try {
			SvnUtil.add(new File(base_localPath +"/zz/g.txt"));
		} catch (SVNException e) {
			
			e.printStackTrace();
		}
	}
	
	/**
	 * 创建远程时，其只copy源地址中子文件或目录。当目标地址存在时，会将源地址目录拷过去
	 * 
	 * @throws SVNException
	 */
	@Test
	void createBranch() throws SVNException {
		// String baseUrl = "svn://172.18.195.101:3690/svn/";
		String baseUrl = "https://zhengfan:8088/svn/demo/";
		String sourceURL = baseUrl + "/branches/dev";
		String destinationURL = baseUrl + "branches/devs";
		SVNURL srcSVNURL = SVNURL.parseURIEncoded(sourceURL);
		SVNURL dstSVNURL = SVNURL.parseURIEncoded(destinationURL);

		SVNCopyClient copyClient = SVNClientManager.newInstance().getCopyClient();
		copyClient.doCopy(new SVNCopySource[] { new SVNCopySource(SVNRevision.HEAD, SVNRevision.HEAD, srcSVNURL) },
				dstSVNURL, false, false, false, "Creating a new branch", null);
	}

	@Test
	void deleteBranch() throws SVNException {
		String url = "svn://172.18.195.101:3690/svn/branches/test-branch";
		// String url = "https://zhengfan:8088/svn/demo/branches/test";
		SVNCommitInfo commitInfo = SvnUtil.deleteBranch(url, "del");
		System.out.println(commitInfo);
	}

	@Test
	void switchBranch() {
		String url = "https://zhengfan:8088/svn/demo/branches/dev";
		String path = "/Users/wu_tengda/Downloads/svn-test/zz";
		//    	String url = "svn://172.18.195.101/svn/branches/test";
		//    	String path = "/Users/wu_tengda/Downloads/svn-test/svn/trunk";
		try {
			SvnUtil.switchBranch(path, url, true, false, username, password);
		} catch (SVNException e) {

			e.printStackTrace();
		}
	}
	
	@Test
	void mergeBranch() {
		String srcUrl = "https://zhengfan:8088/svn/demo/branches/dev";
		String targetUrl = "https://zhengfan:8088/svn/demo/branches/devs";
		String path = "/Users/wu_tengda/Downloads/svn-test/zz";
		try {
			SvnUtil.mergeBranch(srcUrl, targetUrl, path, username, password);
			//SvnUtil.mergeBranch(targetUrl, path, username, password);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Test
	void rollbackAndRevertWorkCopy() {
		try {
			String path = base_localPath+"/zz";
			long[] t = SvnUtil.update(path, username, password);
			System.out.println(Arrays.toString(t));
			SvnUtil.revert(path, username, password);
		} catch (SVNException e) {
			e.printStackTrace();
		}
	}

	
	@Test
	void svnStatus() {
		String path = base_localPath+"/zz";
		try {
			SvnUtil.status(new File(path), null, username, password);
		} catch (SVNException e) {
			e.printStackTrace();
		}
	}
	
	
	@Test
	void diffRemote() {
		String url = "https://zhengfan:8088/svn/demo/branches/dev";
		try {
			String result = SvnUtil.diff(url, SVNRevision.create(23),SVNRevision.HEAD, username, password);
			System.out.println(result);
		} catch (SVNException | IOException e) {
			e.printStackTrace();
		}
	}
	
	
	@Test
	void diffTwoRemote() {
		String url = "https://zhengfan:8088/svn/demo/branches/dev/s/readbe.txt";
		String dstUrl = "https://zhengfan:8088/svn/demo/branches/dev/readbe.txt";
		try {
			String result = SvnUtil.diff(url, SVNRevision.HEAD, dstUrl, SVNRevision.HEAD,username, password);
			System.out.println(result);
		} catch (SVNException | IOException e) {
			e.printStackTrace();
		}
	}
	
	@Test
	void diffTwoWorkCopy() {
		String url = base_localPath + "/zz/s/readbe.txt";
		String dstUrl = base_localPath + "/zz/readbe.txt";
		try {
			System.out.println(SvnTarget.fromFile(new File(dstUrl), SVNRevision.HEAD));
			String result = SvnUtil.diff(new File(url), SVNRevision.HEAD, new File(dstUrl), SVNRevision.HEAD,username, password);
			System.out.println(result);
		} catch (SVNException | IOException e) {
			e.printStackTrace();
		}
	}
	
	@Test
	void conflict() {
		String path = base_localPath + "/zz";
		
		try {
			//long[] revision = SvnUtil.update(path, username, password);
			//System.out.println(Arrays.toString(revision));
			List<SVNStatus> status = SvnUtil.status(new File(path), null, username, password);
			for (SVNStatus svnStatus : status) {
				System.out.println(svnStatus.isConflicted());
			}
			// 过往版本与工作区比较
			System.out.println(SvnUtil.diff(new File(path), SVNRevision.create(36), SVNRevision.WORKING, username, password));
			//SvnUtil.revert(path);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private void listFiles(File file) {
		if (file.isDirectory()) {
			File[] files = file.listFiles();
			if (files != null) {
				for (File f : files) {
					listFiles(f);
				}
			}
		} else {
			System.out.println(file.getAbsolutePath());
		}
	}
}
