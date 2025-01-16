/**
 *
 */
package com.sunsheen.mom.devops.pojo.queue;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2025年1月16日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReadyQueueDto {
	private String jobName;
	
	private String reason;
	
	private String queueId;

}
