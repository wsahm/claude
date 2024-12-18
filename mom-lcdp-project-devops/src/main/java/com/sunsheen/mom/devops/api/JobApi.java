package com.sunsheen.mom.devops.api;

import com.sunsheen.mom.devops.config.JenkinsApiConfig;
import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "job", url = "${mom.jenkins.url}", configuration = {JenkinsApiConfig.class})
public interface JobApi {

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
     * 开始构建
     *
     * @param name 任务名称
     * @return
     */
    @PostMapping(value = "/job/{name}/buildWithParameters")
    ResponseEntity<String> buildWithParameters(@PathVariable("name") String name, @RequestBody Map<String, String> parameters);

    /**
     * 删除任务
     *
     * @param name 任务名称
     * @return
     */
    @Headers("follow-redirects: true")
    @PostMapping(value = "/job/{name}/doDelete")
    void doDelete(@PathVariable("name") String name);

    /**
     * 获取作业
     *
     * @param name
     */
    @GetMapping(value = "/job/{name}/api/json")
    ResponseEntity<String> getJob(@PathVariable("name") String name);

    @GetMapping("job/{name}/lastBuild/logText/progressiveText")
    ResponseEntity<String> progressiveText(@PathVariable("name") String name, @RequestParam("start") int start);

    /**
     * 构建详情
     * @param jobName
     * @param buildNumber
     * @return
     */
    @GetMapping("/job/{jobName}/{buildNumber}/consoleText")
    ResponseEntity<String> consoleText(@PathVariable("jobName") String jobName, @PathVariable("buildNumber") String buildNumber);

}
