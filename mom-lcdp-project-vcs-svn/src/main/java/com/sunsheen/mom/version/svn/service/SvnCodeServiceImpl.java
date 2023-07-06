package com.sunsheen.mom.version.svn.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.svn.properties.SvnProperties;
import com.sunsheen.mom.version.svn.utils.SvnUtil;

import org.springframework.stereotype.Service;
import org.tmatesoft.svn.core.SVNDepth;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.SVNURL;
import org.tmatesoft.svn.core.auth.ISVNAuthenticationManager;
import org.tmatesoft.svn.core.wc.SVNClientManager;
import org.tmatesoft.svn.core.wc.SVNRevision;
import org.tmatesoft.svn.core.wc.SVNUpdateClient;
import org.tmatesoft.svn.core.wc.SVNWCUtil;

import java.io.File;

@Service("svn代码操作")
public class SvnCodeServiceImpl implements RepositoryCodeService {

    private final SvnProperties svnProperties;

    public SvnCodeServiceImpl(SvnProperties svnProperties) {
        this.svnProperties = svnProperties;
    }

    @Override
    public Object pull() {
        return null;
    }

    @Override
    public Restful pull(String repository) {
        String url = svnProperties.getBaseUrl() + repository;
        String localPath = svnProperties.getBaseLocalPath() + repository;
        String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
        try {
        	long revision = SvnUtil.checkout(url, localPath, username, password);
        	/*
            // 创建SVN库的URL
            SVNURL svnUrl = SVNURL.parseURIEncoded(url);
            // 创建SVN客户端管理器，并设置用户身份认证信息
            ISVNAuthenticationManager authManager = SVNWCUtil.createDefaultAuthenticationManager(username, password);
            SVNClientManager clientManager = SVNClientManager.newInstance(SVNWCUtil.createDefaultOptions(true), authManager);
            // 执行checkout操作
            SVNUpdateClient updateClient = clientManager.getUpdateClient();
            long revision = updateClient.doCheckout(svnUrl, new File(localPath), SVNRevision.HEAD, SVNRevision.HEAD, SVNDepth.INFINITY, false);
            */
            return Restful.builder().msg("Checkout完成").data(revision).build();
        } catch (SVNException e) {
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).msg("Checkout操作失败").build();
        }
    }

    @Override
    public Object pull(String account, String repositoryUrl) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Object push() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Object push(String account, String repositoryUrl) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Object commit() {
        // TODO Auto-generated method stub
        return null;
    }
}
