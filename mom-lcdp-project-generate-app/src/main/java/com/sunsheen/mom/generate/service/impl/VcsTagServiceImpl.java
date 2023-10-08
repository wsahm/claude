/**
 * 
 */
package com.sunsheen.mom.generate.service.impl;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsTagService;
import com.sunsheen.mom.version.common.constants.CodeConstants;
import com.sunsheen.mom.version.common.pojo.ProjectReleaseDto;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import com.sunsheen.mom.version.gogs.utils.GitUtil;

import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsBranchServiceImpl
 */
@Service
public class VcsTagServiceImpl implements VcsTagService {
	@Autowired
	private RepositoryTagService repositoryTagService;
	
	@Autowired
	private RepositoryBranchService repositoryBranchService;

	@Autowired
	private GlobalProperties globalProperties;

	@Override
	public Restful getTagList(String projectName) {
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();

		return repositoryTagService.getReleaseList(projectPath, projectName);
	}

	@Override
	public Restful add(String projectName, ProjectReleaseDto projectReleaseDto) {
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
		String branchName = projectReleaseDto.getBranchName();
		String fullMessage = projectReleaseDto.getAuthor().getAccount() + CodeConstants.SEPERATOR
				+ projectReleaseDto.getDescription();
		if (CharSequenceUtil.isEmpty(branchName)) {
			return repositoryTagService.createRelease(projectPath, projectName, projectReleaseDto.getTagName(), "",
					fullMessage);
		}
		Restful<String> restful = repositoryBranchService.getBranchCommitId(projectPath, projectName);		
		if (restful.getCode() == Restful.CODE_ERROR) {
			return restful;
		}
		String commitId = restful.getData();
		return repositoryTagService.createRelease(projectPath, projectName, projectReleaseDto.getTagName(), commitId,
				fullMessage);
	}

	@Override
	public Restful delete(String projectName, String tagName) {
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();

		return repositoryTagService.deleteRelease(projectPath, projectName, tagName);
	}

}
