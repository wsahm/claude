/**
 * 
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.common.helper.JsonHelper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.DasIamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitHistoryDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitListDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsLogService;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type LogServiceImpl
 */
@Service
public class VcsLogServiceImpl implements VcsLogService {
	private final GlobalProperties globalProperties;

	private final DasIamApi dasIamApi;

	private final RepositoryCodeService repositoryCodeService;

	public VcsLogServiceImpl(GlobalProperties globalProperties, DasIamApi dasIamApi,
			RepositoryCodeService repositoryCodeService) {
		this.globalProperties = globalProperties;
		this.dasIamApi = dasIamApi;
		this.repositoryCodeService = repositoryCodeService;
	}

	@Override
	public Restful<List<CommitHistoryDto>> getCommitHistory(CommitListDto commitListDto) {
		String projectName = commitListDto.getProjectName();
		String branchName = commitListDto.getBranchName();
		String commitHistoryLogPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString()
				+ File.separator + branchName + ProjectConstants.SUFFIX_COMMIT_LOG;

		List<String> commitList = FileUtil.readLines(FileUtil.touch(commitHistoryLogPath), StandardCharsets.UTF_8);
		// 翻转以实现提交降序
		CollUtil.reverse(commitList);
		if (commitListDto.getPage() == null || commitListDto.getLimit() == null) {
			List<CommitHistoryDto> result = new ArrayList<>();
			for (String commitItem : commitList) {
				if (CharSequenceUtil.isBlank(commitItem)) {
					continue;
				}
				CommitHistoryDto commitHistoryDto = JsonHelper.toBean(commitItem, CommitHistoryDto.class);
				result.add(commitHistoryDto);
			}
			return Restful.<List<CommitHistoryDto>>builder().code(Restful.CODE_OK).data(result).count(result.size())
					.build();
		}

		return getCommitHistoryWithPanation(commitListDto, commitList);
	}

	private Restful<List<CommitHistoryDto>> getCommitHistoryWithPanation(CommitListDto commitListDto,
			List<String> commitList) {
		List<CommitHistoryDto> result = new ArrayList<>();
		int page = Math.max(0, commitListDto.getPage() - 1);
		int limit = commitListDto.getLimit();
		int startIndex = page * limit;
		int endIndex = startIndex + limit;
		int count = 0;

		for (String commitItem : commitList) {
			if (CharSequenceUtil.isBlank(commitItem)) {
				continue;
			}
			count++;
			if (startIndex < count && endIndex >= count) {
				CommitHistoryDto commitHistoryDto = JsonHelper.toBean(commitItem, CommitHistoryDto.class);
				result.add(commitHistoryDto);
			}
		}

		return Restful.<List<CommitHistoryDto>>builder().code(Restful.CODE_OK).data(result).count(count).build();
	}

	@Override
	public Restful addCommit(String projectPath, String projectName, String token, Commit commit) {
		ResponseEntity<String> res = dasIamApi.getPayload(token);
		if (res.getStatusCode().compareTo(HttpStatus.OK) != 0) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("获取载荷出现问题").build();
		}
		String body = res.getBody();
		if (CharSequenceUtil.isEmpty(body)) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("载荷为空").build();
		}

		Restful<String> currentBranchRestful = repositoryCodeService.getCurrentBranch(projectPath, projectName);
		String branchName = currentBranchRestful.getCode() == Restful.CODE_OK ? currentBranchRestful.getData() : "";
		Map<String, Object> payloadMap = JsonHelper.toMap(body);
		String account = payloadMap.getOrDefault("account", "").toString();

		CommitHistoryDto commitHistory = new CommitHistoryDto();

		commitHistory.setCommitMsg(commit.getMessage());
		commitHistory.setCommitId(commit.getCommitId());
		commitHistory.setBranchName(branchName);
		commitHistory.setCommitTime(commit.getDate());
		commitHistory.getAuthor().setAccount(account);

		FileUtil.appendUtf8Lines(Arrays.asList(JsonHelper.toJson(commitHistory)),
				projectPath + File.separator + branchName + ProjectConstants.SUFFIX_COMMIT_LOG);

		return Restful.builder().msg("增加提交信息成功").build();
	}

}
