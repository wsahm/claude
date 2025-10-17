/**
 * 
 */
package com.sunsheen.mom.generate.pojo.dto.vcs;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type CommitListDto
 * 接收前端参数
 */
@Data
@NoArgsConstructor
public class CommitListDto {
	/**
	 * 工程名
	 */
	private String projectName;

    /**
     * 类型 1前端，2后端
     */
    private Integer type;
	
	/**
	 * 分支名
	 */
	private String branchName;
	
	private Integer page;
	
	private Integer limit;

}
