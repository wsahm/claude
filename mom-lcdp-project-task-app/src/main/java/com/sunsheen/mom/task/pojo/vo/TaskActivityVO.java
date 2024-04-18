package com.sunsheen.mom.task.pojo.vo;

import lombok.Data;

/**
 * @author xiangwei
 **/
@Data
public class TaskActivityVO {
	/**
	 * 任务相关信息
	 */
	private String taskTitle;
	private String taskId;
	private String projectId;
	private Integer completionPer;
	private Integer taskState;

	/**
	 * 任务活动操作者标识
	 */
	private String taskExecId;
	/**
	 * 操作者名称
	 */
	
	private String operatorName;
	/**
	 * 操作者账号
	 */
	private String operatorAccount;
	
	private String taskEndTime;
	
	private String taskStartTime;
	
	private String taskDesc;
}
