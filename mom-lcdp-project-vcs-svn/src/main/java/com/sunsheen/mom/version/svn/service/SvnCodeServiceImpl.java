package com.sunsheen.mom.version.svn.service;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.svn.constants.SvnConstants;
import com.sunsheen.mom.version.svn.properties.SvnProperties;
import com.sunsheen.mom.version.svn.utils.SvnUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNErrorMessage;
import org.tmatesoft.svn.core.SVNException;

import java.io.File;

/**
 * @author zhengfan
 * @Date 2023年7月
 * @Type SvnCodeServiceImpl
 */
@Service("svn代码操作")
@Slf4j
public class SvnCodeServiceImpl implements RepositoryCodeService {
    private final String username;
    private final String password;
    private final SvnProperties svnProperties;

    public SvnCodeServiceImpl(SvnProperties svnProperties) {
        this.svnProperties = svnProperties;
        this.username = svnProperties.getUsername();
        this.password = svnProperties.getPassword();
    }

    @Override
    public Restful pull(String account, String repository) {
        String url = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + SvnConstants.TRUNK;
        String localPath = svnProperties.getBaseLocalPath() + account + File.separator + repository;
        try {
            long revision = SvnUtil.checkout(url, localPath, username, password);

            return Restful.builder().msg("拉取代码成功").data(revision).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("拉取代码失败").build();
        }
    }

    @Override
    public Restful push(String account, String repository, String commitMsg) {
        String localPath = svnProperties.getBaseLocalPath() + account + File.separator + repository;
        try {
            SvnUtil.add(localPath);
            SVNCommitInfo commitInfo = SvnUtil.commit(localPath, commitMsg, username, password);
            SVNErrorMessage errorMessage = commitInfo.getErrorMessage();
            if (errorMessage == null) {
                return Restful.builder().code(Restful.CODE_OK).msg("推送成功").build();
            }
            return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败" + errorMessage.getMessage()).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败，发生异常").build();
        }
    }

    @Override
    public Restful clone(String account, String repository, boolean isForce) {
        String url = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + SvnConstants.TRUNK;
        String localPath = svnProperties.getBaseLocalPath() + account + File.separator + repository;

        if (FileUtil.exist(localPath) && !isForce) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("克隆失败，该地址下已有文件存在").build();
        }
        FileUtil.del(localPath);
        try {
            long revision = SvnUtil.checkout(url, localPath, username, password);

            return Restful.builder().msg("克隆代码成功").data(revision).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("克隆代码失败").build();
        }
    }


}
