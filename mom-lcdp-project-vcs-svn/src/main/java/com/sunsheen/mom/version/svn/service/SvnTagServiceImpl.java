/**
 * 
 */
package com.sunsheen.mom.version.svn.service;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import com.sunsheen.mom.version.svn.properties.SvnProperties;

/**
 * @author zhengfan
 * @Date 2023年7月19日
 * @Type SvnTagServiceImpl
 */
@Service("svn tag实现")
public class SvnTagServiceImpl implements RepositoryTagService{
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
		
		return RepositoryTagService.super.createRelease(account, repository, tagName, commitId, tagMessage);
	}

	@Override
	public Restful getReleaseList(String account, String repository, String tagName) {
		// TODO Auto-generated method stub
		return RepositoryTagService.super.getReleaseList(account, repository, tagName);
	}

	@Override
	public Restful deleteRelease(String account, String repository, String tagName) {
		// TODO Auto-generated method stub
		return RepositoryTagService.super.deleteRelease(account, repository, tagName);
	}

	@Override
	public Restful exportIncrementalPackage(String account, String repository, String name, String oldCommit,
			String newCommit) {
		// TODO Auto-generated method stub
		return RepositoryTagService.super.exportIncrementalPackage(account, repository, name, oldCommit, newCommit);
	}

}
