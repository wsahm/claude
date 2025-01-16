/**
 *
 */
package com.sunsheen.mom.devops.pojo.queue;

import java.util.List;
import java.util.Map;

import lombok.Data;

/**
 * @author zhengfan
 * @date 2025年1月16日
 */
@Data
public class JenkinsReadyQueueDto {
	
	private List<Item> items;
	
	@Data
	public static class Item {
		private String id;
		private String why;
		private String params;
		private Long buildableStartMilliseconds;
		private Map<String, Object> task;
		
		public String findJobName() {
			if (task == null) {
				return "";
			}
			return task.getOrDefault("name", "").toString();
		}
	}

}
