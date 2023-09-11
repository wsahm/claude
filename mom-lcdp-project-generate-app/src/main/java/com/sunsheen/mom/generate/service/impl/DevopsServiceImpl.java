package com.sunsheen.mom.generate.service.impl;

import com.offbytwo.jenkins.helper.BuildConsoleStreamListener;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.DasApi;
import com.sunsheen.mom.generate.listener.JenkinsBuildConsoleStreamListener;
import com.sunsheen.mom.generate.service.DevopsService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class DevopsServiceImpl implements DevopsService {

    private final DasApi dasApi;

    private final JenkinsService jenkinsService;

    private final Set<String> devopsSignal;

    public DevopsServiceImpl(JenkinsService jenkinsService, DasApi dasApi,
                             @Qualifier("devops-signal") Set<String> devopsSignal) {
        this.jenkinsService = jenkinsService;
        this.devopsSignal = devopsSignal;
        this.dasApi = dasApi;
    }

    @Override
    public Restful build(String projectName) {
        Map<String, String> params = new HashMap<>();
        params.put("PROJECT_NAME", projectName);
        addSignal(projectName);
        return jenkinsService.buildJob(projectName, params);
    }

    @Override
    public Restful delSignal(String projectName, String appId) {
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        System.out.println(projectName + ":" + appId);
        Timer timer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                formData.add("appId", appId);
                dasApi.stop(formData);
                dasApi.start(formData);
                devopsSignal.remove(projectName);
            }
        };
        // 在10秒后执行任务
        timer.schedule(task, 1000 * 20);
        return Restful.builder().msg("[" + projectName + "]发布完成").build();
    }

    @Override
    public Restful addSignal(String projectName) {
        if (devopsSignal.contains(projectName)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]发布中").build();
        }
        devopsSignal.add(projectName);
        return Restful.builder().msg("[" + projectName + "]发布成功").build();
    }

    @Override
    public Restful getSignal(String projectName) {
        if (devopsSignal.contains(projectName)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectName + "]发布中").build();
        }
        String result = "http://gateway.das.sunsheen.cn/" + projectName;
        return Restful.builder().data(result).msg("[" + projectName + "]未发布").build();
    }

    @Override
    public Restful clearSignal(String projectName) {
        devopsSignal.remove(projectName);
        return Restful.builder().msg("应用发布状态清除成功").build();
    }

    static int a = 0;

    @Override
    public SseEmitter getJobConsole(String projectName) {
        SseEmitter sseEmitter = new SseEmitter(-1L);
        BuildConsoleStreamListener buildConsoleStreamListener = new JenkinsBuildConsoleStreamListener(sseEmitter);
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            jenkinsService.getJobConsole(projectName, buildConsoleStreamListener, 1, 60 * 10);
        });
        return sseEmitter;
    }
}
