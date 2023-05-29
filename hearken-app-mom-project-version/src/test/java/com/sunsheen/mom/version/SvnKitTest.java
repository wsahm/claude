/**
 * 
 */
package com.sunsheen.mom.version;

import java.io.File;
import java.util.Collection;

import org.junit.jupiter.api.Test;
/**
 * @author zhengfan
 * @Date 2023年5月29日
 * @Type SvnKitTest
 */
import org.tmatesoft.svn.core.*;
import org.tmatesoft.svn.core.auth.ISVNAuthenticationManager;
import org.tmatesoft.svn.core.internal.io.dav.DAVRepositoryFactory;
import org.tmatesoft.svn.core.internal.io.fs.FSRepositoryFactory;
import org.tmatesoft.svn.core.internal.io.svn.SVNRepositoryFactoryImpl;
import org.tmatesoft.svn.core.io.SVNRepository;
import org.tmatesoft.svn.core.io.SVNRepositoryFactory;
import org.tmatesoft.svn.core.wc.*;

public class SvnKitTest {
    public static void main(String[] args) {
        // 初始化SVN库
        DAVRepositoryFactory.setup();
        SVNRepositoryFactoryImpl.setup();
        FSRepositoryFactory.setup();

        // SVN仓库URL
        String url = "http://svn.pd.sunsheen.cn/svn//repository";
        // 用户名和密码
        String username = "zhengfan";
        String password = "100200";
        
        SVNClientManager clientManager = SVNClientManager.newInstance();
        try {
            SVNURL repositoryURL = SVNURL.parseURIEncoded(url);

            // 检出代码到本地目录
            SVNUpdateClient updateClient = clientManager.getUpdateClient();
            updateClient.setIgnoreExternals(false); // 可选设置
            updateClient.doCheckout(repositoryURL, new File("D:\\hearken-das-workplace\\svn-test"), SVNRevision.HEAD, SVNRevision.HEAD, SVNDepth.INFINITY, false);

            // 其他SVN操作，如更新、提交等
            // ...

        } catch (SVNException e) {
            e.printStackTrace();
        } finally {
            clientManager.dispose();
        }
    }
    
    @Test
    private void testList() {

    	        

    }
}
