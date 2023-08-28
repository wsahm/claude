package com.sunsheen.mom.devops.service;

import com.sunsheen.mom.common.pojo.Restful;

import java.util.Map;

public interface JenkinsService {

    /**
     * 获取所有作业
     *
     * @return
     */
    Restful getJobs();


    /**
     * 创建作业
     *
     * @param jobName
     * @param xml
     * @return
     */
    Restful createJob(String jobName, String xml);

    /**
     * 构建作业
     *
     * @param jobName
     * @param parameters
     * @return
     */
    Restful buildJob(String jobName, Map<String, String> parameters);

    /**
     * 获取指定作业属性
     *
     * @param jobName
     * @return
     */
    Restful getJob(String jobName);

    /**
     * 删除作业
     *
     * @param jobName
     * @return
     */
    Restful delJob(String jobName);

    /**
     * 修改作业
     *
     * @param jobName
     * @param xml
     * @return
     */
    Restful updJob(String jobName, String xml);

    /**
     * 终止作业
     *
     * @param jobName
     * @return
     */
    Restful TerminateJob(String jobName);

    /**
     * 根据项目名获取回调url
     *
     * @param projectName
     * @return
     */
    Restful getHookUrl(String projectName);
}
