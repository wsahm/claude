package com.sunsheen.cn.mom.version.svn;


import org.junit.jupiter.api.Test;
import org.tmatesoft.svn.core.SVNDepth;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.SVNURL;
import org.tmatesoft.svn.core.auth.ISVNAuthenticationManager;
import org.tmatesoft.svn.core.wc.SVNClientManager;
import org.tmatesoft.svn.core.wc.SVNRevision;
import org.tmatesoft.svn.core.wc.SVNUpdateClient;
import org.tmatesoft.svn.core.wc.SVNWCUtil;

import java.io.File;

public class SvnKitTest {

    // 用户名和密码
    private String username = "admin";
    private String password = "admin";
    String base_url = "svn://172.18.195.101:3690";
    String base_localPath = "/Users/wu_tengda/Downloads/svn-test";


    @Test
    public void pull() {
        String url = base_url + "/svn";
        String localPath = base_localPath + "/svn";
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
            // 列出本地目录中的文件
            listFiles(new File(localPath));

            System.out.println("Checkout完成，最新的修订版本号为: " + revision);
        } catch (SVNException e) {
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
