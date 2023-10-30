/**
 * 
 */
package com.sunsheen.mom.generate.service.vcs;

import java.util.List;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.BranchListDto;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsBranchService
 */
public interface VcsBranchService {
	/**
	 * 分支列表
	 * 
	 * @return
	 */
	Restful<List<BranchListDto>> getBranchList(String projectName);
}
