package com.sunsheen.mom.devops.api;

import com.sunsheen.mom.devops.config.JenkinsApiConfig;
import com.sunsheen.mom.devops.pojo.queue.JenkinsReadyQueueDto;
import com.sunsheen.mom.devops.pojo.view.CreateViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 
 * @author zhengfan
 * @date 2025年1月9日
 */
@FeignClient(name = "view-api", url = "${mom.jenkins.url}", configuration = {JenkinsApiConfig.class})
public interface ViewApi {
	
	/**
	 * 删除视图
	 * @param viewName 视图名称
	 * @return
	 */
	@PostMapping("/view/{viewName}/doDelete")
	ResponseEntity<String> deleteView(@PathVariable("viewName") String viewName);


	/**
	 * 创建视图
	 * @param createViewDto 创建视图参数
	 * @return
	 */
	@PostMapping(value = "/createView", consumes = "application/x-www-form-urlencoded")
	ResponseEntity<String> createView(@RequestBody CreateViewDto createViewDto);

	/**
	 * 查询视图
	 * @param viewName 视图名称
	 * @return
	 */
	@GetMapping("/view/{viewName}")
	ResponseEntity<String> getView(@PathVariable("viewName") String viewName);
}
