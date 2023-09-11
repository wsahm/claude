package com.sunsheen.mom.devops.service.impl;

import com.offbytwo.jenkins.JenkinsServer;
import com.offbytwo.jenkins.helper.BuildConsoleStreamListener;
import com.offbytwo.jenkins.model.Executable;
import com.offbytwo.jenkins.model.JobWithDetails;
import com.offbytwo.jenkins.model.QueueItem;
import com.offbytwo.jenkins.model.QueueReference;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

@Service
public class JenkinsServiceImpl implements JenkinsService {

    private final JenkinsServer jenkinsServer;

    private final JenkinsProperties jenkinsProperties;

    public JenkinsServiceImpl(JenkinsServer jenkinsServer, JenkinsProperties jenkinsProperties) {
        this.jenkinsServer = jenkinsServer;
        this.jenkinsProperties = jenkinsProperties;
    }

    @Override
    public Restful getJobs() {
        return null;
    }

    @Override
    public Restful createJob(String jobName, String jobXml) {
        try {
            jenkinsServer.createJob(jobName, jobXml, true);
        } catch (IOException e) {
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).build();
        }
        return Restful.builder().build();
    }

    @Override
    public Restful buildJob(String jobName, Map<String, String> parameters) {
        try {
            // 1.获取Job信息
            JobWithDetails job = jenkinsServer.getJob(jobName);
            // 2.使用构建参数执行本次构建
            QueueReference queueReference = job.build(parameters, true);
            QueueItem queueItem = jenkinsServer.getQueueItem(queueReference);
            // 3.获取构建的buildNumber
            Executable executable = queueItem.getExecutable();
            // 这边需要进行一下轮训
            while (executable == null) {
                executable = jenkinsServer.getQueueItem(queueReference).getExecutable();
            }
            Long number = executable.getNumber();
            return Restful.builder().data(number).build();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Restful.builder().code(Restful.CODE_ERROR).build();
    }

    @Override
    public Restful getJob(String jobName) {
        return null;
    }

    @Override
    public Restful delJob(String jobName) {
        try {
            jenkinsServer.deleteJob(jobName, true);
        } catch (IOException e) {
            e.printStackTrace();
            return Restful.builder().code(Restful.CODE_ERROR).build();
        }
        return Restful.builder().build();
    }

    @Override
    public Restful updJob(String jobName, String xml) {
        return null;
    }

    @Override
    public Restful terminateJob(String jobName) {
        return null;
    }

    @Override
    public Restful getJobConsole(String jobName, BuildConsoleStreamListener listener,
                                 int poolingInterval, int poolingTimeout) {
        try {
            JobWithDetails job = jenkinsServer.getJob(jobName);
            job.getLastBuild().details().streamConsoleOutput(listener, poolingInterval, poolingTimeout);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return Restful.builder().build();
    }

    @Override
    public Restful getHookUrl(String projectName) {
        try {
            URI uri = new URI(jenkinsProperties.getUrl());
            StringBuffer address = new StringBuffer(uri.getHost());
            if (uri.getPort() > 0) {
                address.append(":");
                address.append(uri.getPort());
            }
            String url = "http://" + jenkinsProperties.getUsername() + ":" + jenkinsProperties.getToken()
                    + "@" + address + "/generic-webhook-trigger/invoke?token=" + projectName;
            return Restful.<String>builder().data(url).build();
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
        return Restful.<String>builder().code(Restful.CODE_ERROR).build();
    }
}
