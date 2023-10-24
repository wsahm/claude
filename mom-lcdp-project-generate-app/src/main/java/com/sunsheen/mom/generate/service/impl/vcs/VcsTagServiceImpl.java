/**
 * 
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import java.nio.file.Paths;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.vcs.VcsTagService;
import com.sunsheen.mom.version.common.constants.CodeConstants;
import com.sunsheen.mom.version.common.pojo.ProjectReleaseDto;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryTagService;

import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsBranchServiceImpl
 */
@Service
public class VcsTagServiceImpl implements VcsTagService {

	private final RepositoryTagService repositoryTagService;

	private final RepositoryBranchService repositoryBranchService;

	private final GlobalProperties globalProperties;

	public VcsTagServiceImpl(RepositoryTagService repositoryTagService, RepositoryBranchService repositoryBranchService,
			GlobalProperties globalProperties) {
		this.repositoryTagService = repositoryTagService;
		this.repositoryBranchService = repositoryBranchService;
		this.globalProperties = globalProperties;
	}

	@Override
	public Restful getTagList(String projectName) {
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();

		return repositoryTagService.getReleaseList(projectPath, projectName);
	}

	@Override
	public Restful add(String projectName, ProjectReleaseDto projectReleaseDto) {
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
		String branchName = projectReleaseDto.getBranchName();
		String commitId = projectReleaseDto.getCommitId();
		String fullMessage = projectReleaseDto.getAuthor().getAccount() + CodeConstants.SEPERATOR
				+ projectReleaseDto.getDescription();
		// 分支名为空
		if (CharSequenceUtil.isEmpty(branchName)) {
			return repositoryTagService.createRelease(projectPath, projectName, projectReleaseDto.getTagName(), "",
					fullMessage);
		}
		// 提交id为空，获取所在分支最新id
		if (CharSequenceUtil.isEmpty(commitId)) {
			Restful<String> restful = repositoryBranchService.getBranchCommitId(projectPath, projectName, branchName);
			if (restful.getCode() == Restful.CODE_ERROR) {
				return restful;
			}
			commitId = restful.getData();
		}

		return repositoryTagService.createRelease(projectPath, projectName, projectReleaseDto.getTagName(), commitId,
				fullMessage);
	}

	@Override
	public Restful delete(String projectName, String tagName) {
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();

		return repositoryTagService.deleteRelease(projectPath, projectName, tagName);
	}

}
