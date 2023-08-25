package com.sunsheen.mom.devops.utils;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import com.offbytwo.jenkins.JenkinsServer;
import com.offbytwo.jenkins.model.*;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;

public class JenkinsAPIUtil {
    private static String JENKINS_URL;
    private static String JENKINS_USERNAME;
    private static String JENKINS_PASSWORD;

    @Value("${git.url}")
    public void setRepositoryBaseUrl(String jenkinsUrl) {
        JENKINS_URL = jenkinsUrl;
    }
    @Value("git.username")
    public void setUsername(String username) {
        JENKINS_USERNAME = username;
    }

    @Value("git.password")
    public void setPassword(String password) {
        JENKINS_PASSWORD = password;
    }

    public static JenkinsServer connectJenkins() throws URISyntaxException {
        return new JenkinsServer(new URI(JENKINS_URL), JENKINS_USERNAME, JENKINS_PASSWORD);
    }

    /**
     * 根据配置文件创建为maven的项目作业
     *
     * @param jenkins
     * @param jobName
     * @throws IOException
     */
    public static void createJob(JenkinsServer jenkins, String jobName) throws IOException {
        String jobConfigXml = FileUtils.readFileToString(new File("E:\\jenkins\\config1.xml"), "UTF-8");
        jenkins.createJob(jobName, jobConfigXml);
    }

    /**
     * 构建作业
     *
     * @param jenkins
     * @param jobName
     * @throws IOException
     */
    public static void buildJob(JenkinsServer jenkins, String jobName) throws IOException {
        // 获取 Jenkins 作业
        JobWithDetails job = jenkins.getJob(jobName).details();
        job.build(false);
        BuildResult result = job.getLastBuild().details().getResult();
        // 触发 Jenkins 作业构建
        int buildNumber = job.details().getLastBuild().getNumber();
        System.out.println("Jenkins build started for job " + jobName + " with build number " + buildNumber + "   result:" + result);
    }

}
