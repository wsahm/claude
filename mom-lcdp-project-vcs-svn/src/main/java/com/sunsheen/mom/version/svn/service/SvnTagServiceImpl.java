/**
 *
 */
package com.sunsheen.mom.version.svn.service;

import java.io.File;

import org.springframework.stereotype.Service;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNErrorMessage;
import org.tmatesoft.svn.core.SVNException;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import com.sunsheen.mom.version.svn.constants.SvnConstants;
import com.sunsheen.mom.version.svn.properties.SvnProperties;
import com.sunsheen.mom.version.svn.utils.SvnUtil;

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhengfan
 * @Date 2023年7月19日
 * @Type SvnTagServiceImpl
 */
@Service("svn tag实现")
@Slf4j
public class SvnTagServiceImpl implements RepositoryTagService {
    private final String username;
    private final String password;
    private final SvnProperties svnProperties;

    public SvnTagServiceImpl(SvnProperties svnProperties) {
        this.svnProperties = svnProperties;
        this.username = svnProperties.getUsername();
        this.password = svnProperties.getPassword();
    }

    @Override
    public Restful createRelease(String account, String repository, String tagName, String commitId,
                                 String tagMessage) {
        tagName = SvnConstants.TAGS_S + tagName;
        String dstUrl = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + tagName;
        String srcUrl = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + SvnConstants.TRUNK;
        String localPath = svnProperties.getBaseLocalPath() + account + File.separator + repository;

        if (!FileUtil.exist(localPath)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("您尚未拉取工程，暂无法发布版本").build();
        }
        try {
            SVNCommitInfo commitInfo = SvnUtil.copy(srcUrl, dstUrl, tagMessage, username, password);
            SVNErrorMessage errorMessage = commitInfo.getErrorMessage();
            if (errorMessage == null) {
                return Restful.builder().code(Restful.CODE_OK).msg("创建分支成功").build();
            }
            return Restful.builder().code(Restful.CODE_ERROR).msg("创建分支失败" + errorMessage.getMessage()).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("创建分支失败，发生异常").build();
        }
    }

    @Override
    public Restful deleteRelease(String account, String repository, String tagName) {
        tagName = SvnConstants.TAGS_S + tagName;
        String url = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + tagName;

        try {
            SVNCommitInfo commitInfo = SvnUtil.delete(url, "删除版本", username, password);
            SVNErrorMessage errorMessage = commitInfo.getErrorMessage();
            if (errorMessage == null) {
                return Restful.builder().code(Restful.CODE_OK).msg("删除版本成功").build();
            }
            return Restful.builder().code(Restful.CODE_ERROR).msg("删除版本失败" + errorMessage.getMessage()).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("删除版本失败，发生异常").build();
        }
    }

    @Override
    public Restful getReleaseList(String account, String repository) {
        String srcUrl = svnProperties.getBaseUrl() + repository;
        String path = svnProperties.getBaseLocalPath() + SvnConstants.TMP + File.separator + account + File.separator + repository;
        try {
            // 删除可能存在的工作区
            FileUtil.del(path);
            SvnUtil.checkout(srcUrl, path, username, password);
            File branches = FileUtil.mkdir(path + File.separator + SvnConstants.TAGS);
            return Restful.builder().code(Restful.CODE_OK).data(branches.list()).msg("版本列表获取成功").build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("获取版本列表失败，发生异常").build();
        }
    }

}
