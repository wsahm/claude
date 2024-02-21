package com.sunsheen.mom.devops.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.listener.BuildConsoleStreamListener;
import com.sunsheen.mom.devops.pojo.ConsoleLog;

import java.util.Map;

public interface JenkinsService {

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
     * 删除作业
     *
     * @param jobName
     * @return
     */
    Restful delJob(String jobName);

    /**
     * 获取实时的作业信息
     *
     * @return
     */
    Restful getConsoleOutputText(String jobName, final BuildConsoleStreamListener listener, int poolingInterval, int poolingTimeout) throws InterruptedException;

    /**
     * 获取构建信息
     *
     * @return
     */
    Restful<ConsoleLog> progressiveText(String jobName, int bufferOffset);

    /**
     * 获取某次构建信息
     *
     * @param jobName
     * @param jobNumber
     * @return
     */
    Restful getJobConsoleText(String jobName, String jobNumber);

    /**
     * 判断作业是否存在
     *
     * @param jobName
     * @return
     */
    Restful<Boolean> isJobExist(String jobName);
}
