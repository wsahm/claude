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
	private String projectName;
	
	private String branchName;
	
	private int page;
	
	private int limit;

}
