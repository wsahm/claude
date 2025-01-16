/**
 *
 */
package com.sunsheen.mom.devops.constants;

/**
 * @author zhengfan
 * @date 2025年1月16日
 */
public class JobConstants {
	public static final String TEXT_SIZE_HEADER = "x-text-size";

	public static final String MORE_DATA_HEADER = "x-more-data";

	public static final String COPY_MODE = "copy";

	public static final String QUEUE_READY = "ready";

	public static final String QUEUE_RUNNING = "running";
	
	public static final String RUNNING_JOB_TREE = "computer[executors[currentExecutable[url]],oneOffExecutors[currentExecutable[url]]]";
	
	public static final String RUNNING_JOB_XPATH = "//url"; 
	
	public static final String RUNNING_JOB_WRAPPERS = "builds"; 
}
