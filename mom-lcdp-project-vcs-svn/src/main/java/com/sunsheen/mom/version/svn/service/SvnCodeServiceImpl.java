package com.sunsheen.mom.version.svn.service;

import org.springframework.stereotype.Service;
import org.tmatesoft.svn.core.SVNException;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.svn.properties.SvnProperties;
import com.sunsheen.mom.version.svn.utils.SvnUtil;
/**
 * 
 * @author zhengfan
 * @Date 2023年7月
 * @Type SvnCodeServiceImpl
 */
@Service("svn代码操作")
public class SvnCodeServiceImpl implements RepositoryCodeService {

    private final SvnProperties svnProperties;

    public SvnCodeServiceImpl(SvnProperties svnProperties) {
        this.svnProperties = svnProperties;
    }

    @Override
    public Restful pull(String repository) {
        String url = svnProperties.getBaseUrl() + repository;
        String localPath = svnProperties.getBaseLocalPath() + repository;
        String username = svnProperties.getUsername();
        String password = svnProperties.getPassword();
        try {
        	long revision = SvnUtil.checkout(url, localPath, username, password);
        	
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
    public Restful push(String account, String repositoryUrl) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Object commit() {
        // TODO Auto-generated method stub
        return null;
    }
}
