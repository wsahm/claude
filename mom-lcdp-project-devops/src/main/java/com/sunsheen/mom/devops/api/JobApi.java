package com.sunsheen.mom.devops.api;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.sunsheen.mom.devops.config.JenkinsApiConfig;
import com.sunsheen.mom.devops.pojo.job.JobListDto;

import feign.Headers;

@FeignClient(name = "job", url = "${mom.jenkins.url}", configuration = { JenkinsApiConfig.class })
public interface JobApi {

	/**
	 * 获取所有作业
	 * 
	 * @return
	 */
	@GetMapping("/api/json")
	ResponseEntity<JobListDto> getJobList();

	/**
	 * 获取指定作业详情
	 *
	 * @param name
	 */
	@GetMapping(value = "/job/{name}/api/json")
	ResponseEntity<String> getJob(@PathVariable("name") String name);

	/**
	 * 获取指定作业指定编号信息
	 * 
	 * @param name
	 * @param number
	 * @return
	 */
	@GetMapping(value = "/job/{name}/{number}/api/json")
	ResponseEntity<String> getJobByNumber(@PathVariable("name") String name, @PathVariable("number") String number);

	/**
	 * 获取指定作业指定构建信息
	 * 
	 * @param jobName
	 * @param buildNumber
	 * @return
	 */
	@GetMapping("/job/{jobName}/{buildNumber}/consoleText")
	ResponseEntity<String> consoleText(@PathVariable("jobName") String jobName,
			@PathVariable("buildNumber") String buildNumber);

	/**
	 * 创建任务
	 *
	 * @param name 任务名称
	 * @param xml  xml文件
	 * @return
	 */
	@PostMapping(value = "/createItem", consumes = "application/xml;charset=utf-8")
	ResponseEntity<String> createJob(@RequestParam("name") String name, @RequestBody String xml);

	/**
	 * 创建任务
	 *
	 * @param name     任务名称
	 * @param xml      xml文件
	 * @param viewName 视图名称
	 * @return
	 */
	@PostMapping(value = "/view/{viewName}/createItem", consumes = "application/xml;charset=utf-8")
	ResponseEntity<String> createJob(@RequestParam("name") String name, @RequestBody String xml,
			@PathVariable("viewName") String viewName);

	/**
	 * 复制作业
	 * 
	 * @param name
	 * @param mode
	 * @param from
	 * @return
	 */
	@PostMapping(value = "/createItem", consumes = "application/xml;charset=utf-8")
	ResponseEntity<String> copyJob(@RequestParam("from") String from, @RequestParam(value = "mode") String mode,
			@RequestParam("name") String name);

	/**
	 * 获取配置信息
	 * 
	 * @param name
	 * @return
	 */
	@GetMapping(value = "/job/{name}/config.xml", produces = "application/xml")
	ResponseEntity<String> getJobXml(@PathVariable("name") String name);

	/**
	 * 更新配置信息
	 * 
	 * @param name
	 * @param xml
	 * @return
	 */
	@PostMapping(value = "/job/{name}/config.xml", consumes = "application/xml;charset=utf-8")
	ResponseEntity<String> updateJob(@RequestParam("name") String name, @RequestBody String xml);

	/**
	 * 删除任务
	 *
	 * @param name 任务名称
	 * @return
	 */
	@Headers("follow-redirects: true")
	@PostMapping(value = "/job/{name}/doDelete")
	void doDelete(@PathVariable("name") String name);

	@PostMapping(value = "/job/{name}/build")
	ResponseEntity<String> build(@PathVariable("name") String name);

	/**
	 * 开始构建
	 *
	 * @param name 任务名称
	 * @return
	 */
	@PostMapping(value = "/job/{name}/buildWithParameters", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<String> buildWithParameters(@PathVariable("name") String name, @RequestParam Map<String, String> parameters);

	@GetMapping(value = "/computer/api/xml")
	ResponseEntity<String> findBuildingJob(@RequestParam("tree") String tree, @RequestParam("xpath") String xpath,
			@RequestParam("wrapper") String wrapper);

	/**
	 * 停止任务
	 * 
	 * @param name
	 * @param number
	 * @return
	 */
	@PostMapping(value = "/job/{name}/{number}/stop")
	ResponseEntity<String> stop(@PathVariable("name") String name, @PathVariable("number") String number);

	/**
	 * 构建控制台输出
	 * 
	 * @param name
	 * @param start
	 * @return
	 */
	@GetMapping("job/{name}/lastBuild/logText/progressiveText")
	ResponseEntity<String> progressiveText(@PathVariable("name") String name, @RequestParam("start") int start);

	/**
	 * 最近完成的构建
	 * 
	 * @return
	 */
	@GetMapping("/job/{name}/lastCompletedBuild/api/json")
	ResponseEntity<String> getLastCompletedBuild();

	/**
	 * 正在执行的作业，需要手动获取
	 * 
	 * @return
	 */
	@GetMapping(value = "/widget/ExecutorsWidget/ajax", produces = { MediaType.TEXT_HTML_VALUE })
	ResponseEntity<String> getRunningJob();

	/**
	 * 最近成功的构建
	 * 
	 * @return
	 */
	@GetMapping("/job/{name}/lastSuccessfulBuild/api/json")
	ResponseEntity<String> getLastSuccessfulBuild(@PathVariable("name") String name);

	/**
	 * 最近失败的构建
	 * 
	 * @return
	 */
	@GetMapping("/job/{name}/lastFailedBuild/api/json")
	ResponseEntity<String> getLastFailedBuild(@PathVariable("name") String name);

	/**
	 * 最近一次构建
	 *
	 * @return
	 */
	@GetMapping("/job/{name}/lastBuild/api/json")
	ResponseEntity<String> lastBuild(@PathVariable("name") String name);

	/**
	 * 获取项目的全部构建信息
	 */
	@GetMapping("/job/{jobName}/api/json")
	ResponseEntity<String> getBuildByName(@PathVariable("jobName") String jobName, @RequestParam("tree") String tree);

	/**
	 * 获取等待队列中的构建
	 * 
	 * @return
	 */
	@GetMapping("/queue/api/json")
	ResponseEntity<String> getQueue(@RequestParam("tree") String tree);

}
