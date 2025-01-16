package com.sunsheen.mom.devops.api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sunsheen.mom.devops.config.JenkinsApiConfig;
import com.sunsheen.mom.devops.pojo.queue.JenkinsReadyQueueDto;

/**
 * 
 * @author zhengfan
 * @date 2025年1月9日
 */
@FeignClient(name = "queue-api", url = "${mom.jenkins.url}", configuration = {JenkinsApiConfig.class})
public interface QueueApi {
	
	/**
	 * 获取排队的所有作业
	 * @return
	 */
	@GetMapping("queue/api/json")
	ResponseEntity<JenkinsReadyQueueDto> getQueue();
	
	 /**
     * 队列中信息
     *
     * @param name
     */
    @GetMapping(value = "/queue/item/{number}/api/json")
    ResponseEntity<String> getQueueItem(@PathVariable("number") String name);
    
    /**
     * 取消排队队列
     * @param id
     * @return
     */
    @PostMapping(value = "/queue/cancelItem")
    ResponseEntity<String> cancel(@RequestParam("id") String id);

}
