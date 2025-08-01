package com.sunsheen.mom.devops.service;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.listener.BuildConsoleStreamListener;
import com.sunsheen.mom.devops.pojo.ConsoleLog;
import com.sunsheen.mom.devops.pojo.job.JobItemDto;
import com.sunsheen.mom.devops.pojo.queue.JenkinsLastBuildDto;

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
     * 复制作业
     * @param sourceName
     * @param dstName
     * @return
     */
    Restful<?> copyJob(String sourceName, String dstName);

    /**
     * 无参任务可使用
     * @param jobName
     * @return
     */
    Restful<?> buildJob(String jobName);
    
    /**
     * 构建作业
     *
     * @param jobName
     * @param parameters
     * @return
     */
    Restful buildJob(String jobName, Map<String, String> parameters);
    
    /**
     * 停止作业
     * @param jobName
     * @param jobNumber
     * @return
     */
    Restful<?> stopJob(String jobName, String jobNumber);
    
    /**
     * 获取作业配置
     * @param jobName
     * @return
     */
    Restful<?> getJobXml(String jobName);
    
    /**
     * 修改作业
     * @param jobName
     * @return
     */
    Restful<?> updateJob(String jobName, String xml);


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
    
    Restful<List<JobItemDto>> getJobList();
    
    Restful<?> findJobByName(String name);
    
    Restful<?> findJobByNameAndNumber(String name, String number);
    
    Restful<?> cancelQueue(String id);
    
    Restful<?> findQueue(String status);

    /**
     * 获取项目最新一次构建的信息
     *
     * @param jobName
     * @return
     */
    Restful<JenkinsLastBuildDto> getLastBuild(String jobName);

    /**
     * 根据项目名和commitId获取构建信息
     * @param jobName
     * @param commitId
     * @return
     */
    Restful<List<JenkinsLastBuildDto>> getBuildByNameAndCommitId(String jobName, String commitId);

    /**
     * 获取作业中处于等待状态的构建
     * @param jobName
     * @return
     */
    List<String> findAwaitQueueByJobName(String jobName);
}
