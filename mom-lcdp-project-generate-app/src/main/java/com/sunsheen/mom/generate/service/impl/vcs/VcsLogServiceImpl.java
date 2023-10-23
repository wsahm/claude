/**
 * 
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.common.helper.FileHelper;
import com.sunsheen.jfids.das.common.helper.JsonHelper;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitHistoryDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitListDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.vcs.VcsLogService;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type LogServiceImpl
 */
@Service
public class VcsLogServiceImpl implements VcsLogService {
	private final GlobalProperties globalProperties;

	public VcsLogServiceImpl(GlobalProperties globalProperties) {
		this.globalProperties = globalProperties;
	}

	@Override
	public Restful<List<CommitHistoryDto>> getCommitHistory(CommitListDto commitListDto) {
		String projectName = commitListDto.getProjectName();
		String branchName = commitListDto.getBranchName();
		int page = Math.max(0, commitListDto.getPage() - 1);
		int limit = commitListDto.getLimit();
		int startIndex = page * limit;
		int endIndex = startIndex + limit;
		// 分支名后必须为"，避免出现分支名a,a1的情况
		String branchRegex = ".*" + branchName + "\".*";
		String commitHistoryLogPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString()
				+ File.separator + ProjectManagerConstants.COMMIT_HISTORY_LOG;

		List<CommitHistoryDto> result = new ArrayList<>();
		List<String> commitList = FileHelper.readFileByLine(commitHistoryLogPath);
		
		int count = 0;
		for (String commitItem : commitList) {
			if (!commitItem.matches(branchRegex)) {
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

}
