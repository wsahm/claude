package com.sunsheen.mom.generate.service.impl.vcs;

import java.io.File;
import java.nio.file.Paths;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.common.helper.FileHelper;
import com.sunsheen.jfids.das.common.helper.JsonHelper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.DasIamApi;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitHistoryDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.service.vcs.VcsCodeService;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

import cn.hutool.core.text.CharSequenceUtil;

@Service
public class VcsCodeServiceImpl implements VcsCodeService {
	private final RepositoryCodeService repositoryCodeService;

	private final DevopsService devopsService;

	private final GlobalProperties globalProperties;

	@Autowired
	private DasIamApi dasIamApi;

	public VcsCodeServiceImpl(RepositoryCodeService repositoryCodeService, GlobalProperties globalProperties,
			DevopsService devopsService) {
		this.repositoryCodeService = repositoryCodeService;
		this.globalProperties = globalProperties;
		this.devopsService = devopsService;
	}

	@Override
	public Restful push(String projectName, String commitMsg, String token) {
		Restful r1 = devopsService.devopsState(projectName);
		if (r1.getCode() == Restful.CODE_ERROR) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("上一次发布还未完成").build();
		}

		ResponseEntity<String> res = dasIamApi.getPayload(token);
		if (res.getStatusCode().compareTo(HttpStatus.OK) != 0) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("获取载荷出现问题").build();
		}
		String body = res.getBody();
		if (CharSequenceUtil.isEmpty(body)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("载荷为空").build();
		}
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
		Restful<Commit> restful = repositoryCodeService.push(projectPath, projectName, commitMsg);
		if (restful.getCode() == Restful.CODE_ERROR) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("推送代码失败").build();
		}

		Restful<String> currentBranchRestful = repositoryCodeService.getCurrentBranch(projectPath, projectName);
		String branchName = currentBranchRestful.getCode() == Restful.CODE_OK ? currentBranchRestful.getData() : "";
		Commit commit = restful.getData();
		Map<String, Object> payloadMap = JsonHelper.toMap(body);
		String account = payloadMap.getOrDefault("account", "").toString();

		CommitHistoryDto commitHistory = new CommitHistoryDto();

		commitHistory.setCommitMsg(commitMsg);
		commitHistory.setCommitId(commit.getCommitId());
		commitHistory.setBranchName(branchName);
		commitHistory.setCommitTime(commit.getDate());
		commitHistory.getAuthor().setAccount(account);
		FileHelper.appendFile(projectPath + File.separator + ProjectManagerConstants.COMMIT_HISTORY_LOG,
				JsonHelper.toJson(commitHistory));

		return devopsService.addSignal(projectName);
	}

}
