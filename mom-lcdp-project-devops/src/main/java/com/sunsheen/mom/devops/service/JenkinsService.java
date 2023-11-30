package com.sunsheen.mom.devops.service;

import com.offbytwo.jenkins.helper.BuildConsoleStreamListener;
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
    Restful terminateJob(String jobName);


    /**
     * 获取实时的作业信息
     *
     * @return
     */
    Restful getJobConsole(String jobName, BuildConsoleStreamListener listener,
                          int poolingInterval, int poolingTimeout);

    /**
     * 根据项目名获取回调url
     *
     * @param projectName
     * @return
     */
    Restful getHookUrl(String projectName);
    
    /**
     * 获取某次构建信息
     * 
     * @param jobName
     * @param jobNumber
     * @return
     */
    default Restful getJobConsoleTextUrl(String jobName, String jobNumber) {
    	return null;
    }
}
