package com.sunsheen.mom.devops.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.pojo.view.CreateViewDto;

/**
 * jenkins 视图相关接口
 * @author: wensong
 */
public interface JenkinsViewService {
    /**
     * 创建视图
     * @param createViewDto
     * @return
     */
    Restful<?> createView(CreateViewDto createViewDto);
    /**
     * 删除视图
     */
    Restful<?> deleteView(String name);

    /**
     * 查询是否存在视图
     * @param name
     * @return
     */
    Restful<Boolean> isExistView(String name);

    /**
     * 创建任务
     * @param jobName 任务名称
     * @param jobXml 任务xml
     * @param viewName 视图名称
     */
    Restful<?> createJob(String jobName, String jobXml, String viewName);
}
