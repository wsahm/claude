/**
 * 
 */
package com.sunsheen.mom.task.pojo.enums;

/**
 * @author zhengfan
 * @Date 2023年4月13日
 * @Type TaskStateEnum
 */
public enum TaskStateEnum {
	/**
	 * 待接收任务
	 */
	recevied(0),
	/**
	 * 运行中任务
	 */
	running(1),
	/**
	 * 已完成任务
	 */
	done(2),
	/**
	 * 异常任务
	 */
	error(3);
	private final int code;
	/**
	 * 
	 */
	private TaskStateEnum(int code) {
		this.code = code;
	}
	/**
	 * @return the code
	 */
	public int getCode() {
		return code;
	}
		
}
