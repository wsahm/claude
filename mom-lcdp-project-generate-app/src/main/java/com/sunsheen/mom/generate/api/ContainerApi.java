package com.sunsheen.mom.generate.api;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.common.pojo.dto.container.JenkinsJobCreateDto;
import com.sunsheen.mom.generate.pojo.dto.container.CreateProjectDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "container", url = "${mom.container.url:${mom.gateway.url}}")
public interface ContainerApi {
    /**
     * 创建Jenkins作业
     * @param createProjectDto
     * @return
     */
    @PostMapping("/project/create/hearken")
    Entity<?> createJob(@RequestBody CreateProjectDto createProjectDto);
}
