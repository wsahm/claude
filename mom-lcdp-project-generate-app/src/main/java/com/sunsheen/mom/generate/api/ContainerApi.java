package com.sunsheen.mom.generate.api;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.common.pojo.dto.container.JenkinsJobCreateDto;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.container.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "container", url = "${mom.container.url:${mom.gateway.url}}")
public interface ContainerApi {
    /**
     * 创建Jenkins作业
     * @param createProjectDto
     * @return
     */
    @PostMapping("/project/create/hearken")
    Entity<?> createJob(@RequestBody CreateProjectDto createProjectDto);

    /**
     * 删除Jenkins作业
     * @param projectName
     * @return
     */
    @DeleteMapping("/project/del/{projectName}")
    Entity<?> deleteProject(@PathVariable("projectName") String projectName);

    /**
     * 获取Jenkins作业进度
     * @param projectName
     * @return
     */
    @GetMapping("/jenkins/job/percentage/{projectName}")
    Entity<JobStatusDto> getJobPercentage(@PathVariable("projectName") String projectName);

    /**
     * 创建SpringBoot工程
     * @param dto
     * @return
     */
    @PostMapping("/jenkins/create/springboot")
    Entity<?> createSpringBootJob(@RequestBody CreateSpringBootDto dto);

    /**
     * 获取MOM项目镜像列表
     */
    @GetMapping("/repository/mom/images/project/{projectName}")
    Entity<List<QueryProjectPackageDto>> queryProjectPackage(@PathVariable("projectName") String projectName);

    /**
     * 下载镜像
     * @param projectName
     * @param digest
     * @return
     */
    @GetMapping("/repository/mom/images/download")
    Resource downloadDeployPackage(@RequestParam("projectName") String projectName,
                                   @RequestParam("digest") String digest);

    /**
     * 获取服务列表
     * @return
     */
    @GetMapping("/kubernetes/servers")
    Entity<List<ServiceDto>> getServices();

    /**
     * 使用 SHA256 摘要部署指定镜像
     * @return
     */
    @PostMapping("/kubernetes/apply/256image")
    Entity<?> deployPackage(@RequestParam("repositoryName") String repositoryName,
                            @RequestParam("digest") String digest,
                            @RequestParam("controlNode") String controlNode);

    /**
     * 仅构建MOM镜像
     * @param dto
     * @return
     */
    @PostMapping("/jenkins/mom/create/image")
    Entity<?> createImage(CreateSpringBootDto dto);

    /**
     * 删除镜像
     * @param appId
     * @return
     */
    @DeleteMapping("/repository/mom/images/delete")
    Entity<?> deleteImage(@RequestParam("digest") String appId, @RequestParam("repositoryName") String repositoryName);
}
