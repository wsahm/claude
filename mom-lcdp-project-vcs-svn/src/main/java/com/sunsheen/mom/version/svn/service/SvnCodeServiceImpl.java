package com.sunsheen.mom.version.svn.service;

import java.io.File;

import org.springframework.stereotype.Service;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNErrorMessage;
import org.tmatesoft.svn.core.SVNException;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.svn.properties.SvnProperties;
import com.sunsheen.mom.version.svn.utils.SvnUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * 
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
		String url = svnProperties.getBaseUrl() + repository;
		String localPath = svnProperties.getBaseLocalPath() + account + File.separator + repository;
		try {
			long revision = SvnUtil.checkout(url, localPath, username, password);

			return Restful.builder().msg("Checkout完成").data(revision).build();
		} catch (SVNException e) {
			log.error(e.getMessage(), e);
			return Restful.builder().code(Restful.CODE_ERROR).msg("Checkout操作失败").build();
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
}
