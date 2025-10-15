package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.JenkinsParamDto;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface DevopsService {

	Restful<?> build(String jobName);
	
	Restful buildNoArg(String jobName);
	
	Restful build(JenkinsParamDto jenkinsParamDto);

	Restful appStart(String projectName, String appId);

	Restful devopsState(String projectName);

	SseEmitter getJobConsole(String projectName, Integer type);

	Restful<String> getJobConsoleText(String projectName, String jobNumber, Integer type);

	/**
	 * @return
	 */
	Restful<?> getAllJob();

	/**
	 * @param name
	 * @return
	 */
	Restful<?> findJob(String name);
	
	/**
	 * @param name
	 * @param number
	 * @return
	 */
	Restful<?> findJob(String name, String number);


	/**
	 * 复制作业
	 * 
	 * @param sourceName
	 * @param dstName
	 * @return
	 */
	Restful<?> copyJob(String sourceName, String dstName);

	/**
	 * 停止作业
	 * 
	 * @param jobName
	 * @param jobNumber
	 * @return
	 */
	Restful<?> stopJob(String jobName, String jobNumber);

	/**
	 * 获取作业配置
	 * 
	 * @param jobName
	 * @return
	 */
	Restful<?> getJobXml(String jobName);

	/**
	 * 修改作业
	 * 
	 * @param jobName
	 * @return
	 */
	Restful<?> updateJob(String jobName, String xml);
	
	/**
     * 删除作业
     *
     * @param jobName
     * @return
     */
    Restful<?> delJob(String jobName);

	/**
	 * @param status TODO
	 * @return
	 */
	Restful<?> findQueue(String status);

	/**
	 * @param id
	 * @return
	 */
	Restful<?> cancelQueue(String id);

	/**
	 * 判断作业是否有构建在执行
	 * @param jobName
	 * @return
	 */
	Boolean  isJobRun(String jobName);
}
