/**
 * 
 */
package com.sunsheen.mom.generate.service.vcs;

import java.util.List;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitHistoryDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitListDto;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type LogService
 */
public interface VcsLogService {

	/**
	 * 获取提交记录
	 * 
	 * @param commitListDto
	 * @return
	 */
	Restful<List<CommitHistoryDto>> getCommitHistory(CommitListDto commitListDto);
}
