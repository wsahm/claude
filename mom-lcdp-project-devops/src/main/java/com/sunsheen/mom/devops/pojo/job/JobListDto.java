/**
 *
 */
package com.sunsheen.mom.devops.pojo.job;

import java.util.List;

import com.sunsheen.mom.devops.pojo.BaseModel;

import lombok.Data;

/**
 * @author zhengfan
 * @date 2025年1月9日
 */
@Data
public class JobListDto extends BaseModel{
	
	private List<JobItemDto> jobs;

}
