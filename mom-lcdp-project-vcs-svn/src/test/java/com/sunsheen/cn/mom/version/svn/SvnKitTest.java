package com.sunsheen.cn.mom.version.svn;


import java.io.File;

import org.junit.jupiter.api.Test;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNDepth;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.SVNURL;
import org.tmatesoft.svn.core.auth.ISVNAuthenticationManager;
import org.tmatesoft.svn.core.io.SVNRepository;
import org.tmatesoft.svn.core.io.SVNRepositoryFactory;
import org.tmatesoft.svn.core.wc.*;

public class SvnKitTest {

    // 用户名和密码
    private String username = "admin";
    private String password = "admin";
    //String base_url = "svn://172.18.195.101:3690";
    //String base_localPath = "/Users/wu_tengda/Downloads/svn-test";
    String base_url = "https://zhengfan:8088/svn/demo";
    String base_localPath = "/Users/wu_tengda/Downloads/svn-test/demo-trunk";

    @Test
    public void pull() {
//        String url = base_url + "/svn";
//        String localPath = "/Users/wu_tengda/Downloads/svn-test/svn";
    	String url = base_url + "/branches/test";
    	String localPath = base_localPath;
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
            long revision = updateClient.doCheckout(svnUrl, new File(localPath), SVNRevision.HEAD, SVNRevision.HEAD, SVNDepth.INFINITY, false);

            // 列出本地目录中的文件
            listFiles(new File(localPath));

            System.out.println("Checkout完成，最新的修订版本号为: " + revision);
        } catch (SVNException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void push() {
        //String url = base_url + "/svn";
    	//String localPath = base_localPath + "/svn";
    	String url = base_url + "/branches/test";
    	String localPath = base_localPath;
        String commitMessage = "Commit message";
        try {
            SVNRepository repository = SVNRepositoryFactory.create(SVNURL.parseURIEncoded(url));
            ISVNAuthenticationManager authManager = SVNWCUtil.createDefaultAuthenticationManager(username, password);
            repository.setAuthenticationManager(authManager);

            SVNClientManager clientManager = SVNClientManager.newInstance();
            SVNCommitClient commitClient = clientManager.getCommitClient();

            SVNCommitPacket commitPacket = commitClient.doCollectCommitItems(
                    new File[]{new File(localPath)},
                    false,
                    false,
                    SVNDepth.INFINITY,
                    null
            );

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
        //String url = base_url + "/svn";
        //String localPath = base_localPath + "/svn/222.txt";
    	//    	String url = base_url + "/branches/test";
    	//    	String localPath = base_localPath + "/zz.txt";
        String commitMessage = "Add file or directory";
        String url = "svn://172.18.195.101:3690/svn/dd.txt";
        String localPath = "/Users/wu_tengda/Downloads/svn-test/svn/dd.txt";
        SVNClientManager clientManager = SVNClientManager.newInstance();
        try {
        	SVNURL svnUrl = SVNURL.parseURIEncoded(url);
            ISVNAuthenticationManager authManager = SVNWCUtil.createDefaultAuthenticationManager(username, password);
            clientManager.setAuthenticationManager(authManager);  
            File commitFile = new File(localPath);
            // 看注释,提交file时，svnUrl为远程仓库中的文件
            SVNCommitInfo commitInfo = clientManager.getCommitClient().doImport(commitFile, svnUrl, commitMessage, null, false, false, SVNDepth.INFINITY);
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
