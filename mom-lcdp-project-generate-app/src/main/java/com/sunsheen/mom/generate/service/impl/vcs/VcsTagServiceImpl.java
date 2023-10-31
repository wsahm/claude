/**
 * 
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.common.model.Result;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.DasRegistryApi;
import com.sunsheen.mom.generate.pojo.dto.vcs.ManagerNodeCreateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.vcs.VcsTagService;
import com.sunsheen.mom.version.common.constants.CodeConstants;
import com.sunsheen.mom.version.common.pojo.ProjectReleaseDto;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryTagService;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsBranchServiceImpl
 */
@Service
public class VcsTagServiceImpl implements VcsTagService {

	private final RepositoryTagService repositoryTagService;

	private final RepositoryBranchService repositoryBranchService;

	private final DasRegistryApi dasRegistryApi;

	private final GlobalProperties globalProperties;

	public VcsTagServiceImpl(RepositoryTagService repositoryTagService, RepositoryBranchService repositoryBranchService,
			DasRegistryApi dasRegistryApi, GlobalProperties globalProperties) {
		this.repositoryTagService = repositoryTagService;
		this.repositoryBranchService = repositoryBranchService;
		this.dasRegistryApi = dasRegistryApi;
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

	@Override
	public Restful getManagerNodes(String token, String refreshToken) {
		Result data = dasRegistryApi.getManageNodes(token, refreshToken).getBody();
		
		return Restful.builder().data(data).build();
	}

	@Override
	public Restful addManagerNode(ManagerNodeCreateDto managerNodeCreateDto, String token, String refreshToken) {
		// TODO Auto-generated method stub
		return null;
	}

}
