package com.sunsheen.mom.devops.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.api.JobApi;
import com.sunsheen.mom.devops.api.ViewApi;
import com.sunsheen.mom.devops.pojo.view.CreateViewDto;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.devops.service.JenkinsViewService;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class JenkinsViewServiceImpl implements JenkinsViewService {
    private final ViewApi viewApi;
    private final JobApi jobApi;
    private final JenkinsService jenkinsService;

    public JenkinsViewServiceImpl(ViewApi viewApi, JobApi jobApi, JenkinsService jenkinsService) {
        this.viewApi = viewApi;
        this.jobApi = jobApi;
        this.jenkinsService = jenkinsService;
    }

    @Override
    public Restful<?> createView(CreateViewDto createViewDto) {
        //先查询是否有视图
        Restful<Boolean> existView = isExistView(createViewDto.getName());
        if (existView.getData()) {
            return Restful.error("视图已存在");
        }
        // 手动将json属性赋值
        createViewDto.setJson(JSONUtil.toJsonStr(createViewDto));
        // 没有视图在增加
        try {
            ResponseEntity<String> response = viewApi.createView(createViewDto);
        }catch (FeignException e) {
            // 302是重定向
            if (e.status() != 302) {
                log.error("创建[{}]视图失败，原因：{}", createViewDto.getName(), e.getMessage());
                e.fillInStackTrace();
                return Restful.error("创建失败", e.getMessage());
            }
        }
        return Restful.ok("");
    }

    @Override
    public Restful<?> deleteView(String name) {
        try {
            // 先判断是否有这个视图
            Restful<Boolean> existView = isExistView(name);
            if (!existView.getData()) {
                return Restful.error("视图不存在");
            }
            viewApi.deleteView(name);
        } catch (FeignException e) {
            if (e.status() != 302) {
                log.error("删除[{}]视图失败，原因：{}", name, e.getMessage());
                e.fillInStackTrace();
                return Restful.error("删除失败", e.getMessage());
            }
        }
        return Restful.ok("");
    }

    @Override
    public Restful<Boolean> isExistView(String name) {
        try {
            ResponseEntity<String> response = viewApi.getView(name);
            return Restful.ok("", response.getStatusCode().equals(HttpStatus.OK));
        } catch (FeignException e) {
            if (e.status() != 302) {
                return Restful.ok("删除失败", false);
            }
            return Restful.ok("", true);
        }
    }

    @Override
    public Restful<?> createJob(String jobName, String jobXml, String viewName) {
        // 判断是否存在该任务
        Restful<Boolean> existJob = jenkinsService.isJobExist(jobName);
        if (existJob.getData()) {
            return Restful.error("任务已存在");
        }

        ResponseEntity<String> response = jobApi.createJob(jobName, jobXml, viewName);
        return Restful.builder().data(response.getStatusCode().value()).build();
    }

}
