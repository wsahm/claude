/**
 * 
 */
package com.sunsheen.mom.version.common.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type BranchListDto
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BranchListDto {
	/**
	 * 分支名
	 */
	private String name;
	/**
	 * 当前分支最新提交
	 */
	private String commitId;

}
