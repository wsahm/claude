/**
 * 
 */
package com.sunsheen.mom.generate.service.vcs;

import com.sunsheen.mom.common.pojo.Restful;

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
	Restful getBranchList(String projectName);
}
