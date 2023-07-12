/**
 * 
 */
package com.sunsheen.mom.version.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import com.sunsheen.mom.version.service.TagService;

/**
 * @author zhengfan
 * @Date 2023年7月12日
 * @Type TagServiceImpl
 */
@Service
public class TagServiceImpl implements TagService {
	@Autowired
	private RepositoryTagService repositoryTagService;

	@Override
	public Restful createRelease(String account, String repository, String tagName, String commitId,
			String tagMessage) {
		return repositoryTagService.createRelease(account, repository, tagName, commitId, tagMessage);
	}

	@Override
	public Restful getReleaseList(String account, String repository, String tagName) {
		return repositoryTagService.getReleaseList(account, repository, tagName);
	}

	@Override
	public Restful deleteRelease(String account, String repository, String tagName) {
		return repositoryTagService.deleteRelease(account, repository, tagName);
	}

	@Override
	public Restful exportIncrementalPackage(String account, String repository, String name, String oldCommit,
			String newCommit) {
		return repositoryTagService.exportIncrementalPackage(account, repository, name, oldCommit, newCommit);
	}

}
