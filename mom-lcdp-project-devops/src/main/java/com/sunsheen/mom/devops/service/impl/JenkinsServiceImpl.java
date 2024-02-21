package com.sunsheen.mom.devops.service.impl;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.api.JobApi;
import com.sunsheen.mom.devops.listener.BuildConsoleStreamListener;
import com.sunsheen.mom.devops.pojo.ConsoleLog;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import feign.FeignException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class JenkinsServiceImpl implements JenkinsService {

    public final static String TEXT_SIZE_HEADER = "x-text-size";

    public final static String MORE_DATA_HEADER = "x-more-data";


    private final JenkinsProperties jenkinsProperties;

    private final JobApi jobApi;

    public JenkinsServiceImpl(JenkinsProperties jenkinsProperties, JobApi jobApi) {
        this.jenkinsProperties = jenkinsProperties;
        this.jobApi = jobApi;
    }

    @Override
    public Restful createJob(String jobName, String jobXml) {
        ResponseEntity<String> response = jobApi.createJob(jobName, jobXml);
        int code = response.getStatusCode().value();
        return Restful.builder().data(code).build();
    }

    @Override
    public Restful buildJob(String jobName, Map<String, String> parameters) {
        ResponseEntity<String> response = jobApi.buildWithParameters(jobName, parameters);
        int code = response.getStatusCode().value();
        if (code == 201) {
            return Restful.builder().msg("成功发起构建").build();
        }
        return Restful.builder().code(Restful.CODE_ERROR).msg("构建失败").build();
    }

    @Override
    public Restful delJob(String jobName) {
        try {
            //删除接口返回是302重定向
            jobApi.doDelete(jobName);
        } catch (FeignException e) {
            if (e.status() != 302) {
                e.fillInStackTrace();
            }
        }
        return Restful.builder().build();
    }

    @Override
    public Restful getConsoleOutputText(String jobName, final BuildConsoleStreamListener listener, int poolingInterval, int poolingTimeout) throws InterruptedException {
        final long startTime = System.currentTimeMillis();
        final long timeoutTime = startTime + (poolingTimeout * 1000);

        int bufferOffset = 0;
        while (true) {
            Thread.sleep(poolingInterval * 1000);
            Restful<ConsoleLog> restful = progressiveText(jobName, bufferOffset);
            ConsoleLog consoleLog = restful.getData();

            String logString = consoleLog.getConsoleLog();
            if (StrUtil.isNotEmpty(logString)) {
                listener.onData(logString);
            }
            if (consoleLog.getHasMoreData()) {
                bufferOffset = consoleLog.getCurrentBufferSize();
            } else {
                listener.finished();
                break;
            }
            long currentTime = System.currentTimeMillis();
            if (currentTime > timeoutTime) {
                break;
            }
        }
        return Restful.builder().build();
    }

    public Restful<ConsoleLog> progressiveText(String jobName, int bufferOffset) {
        ResponseEntity<String> response = jobApi.progressiveText(jobName, bufferOffset);
        ConsoleLog consoleLog = new ConsoleLog(response.getBody(), false, bufferOffset);
        String textSize = response.getHeaders().getFirst(TEXT_SIZE_HEADER);
        String moreData = response.getHeaders().getFirst(MORE_DATA_HEADER);
        if (StrUtil.isNotEmpty(moreData)) {
            consoleLog.setHasMoreData(Boolean.TRUE.toString().equals(moreData));
        }
        if (StrUtil.isNotEmpty(textSize)) {
            consoleLog.setCurrentBufferSize(Integer.parseInt(textSize));
        }
        return Restful.<ConsoleLog>builder().data(consoleLog).build();
    }


    @Override
    public Restful getJobConsoleText(String jobName, String jobNumber) {
        ResponseEntity<String> response = jobApi.consoleText(jobName, jobNumber);
        return Restful.<String>builder().data(response.getBody()).build();
    }

    @Override
    public Restful<Boolean> isJobExist(String jobName) {
        ResponseEntity<String> response = jobApi.getJob(jobName);
        int code = response.getStatusCode().value();
        if (code == 404) {
            return Restful.<Boolean>builder().data(false).build();
        }
        return Restful.<Boolean>builder().data(true).build();
    }
}
