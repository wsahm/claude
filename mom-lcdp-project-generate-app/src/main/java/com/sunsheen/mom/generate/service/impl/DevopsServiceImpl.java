package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.service.DevopsService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class DevopsServiceImpl implements DevopsService {

    private final JenkinsService jenkinsService;

    private final Set<String> devopsSignal;

    public DevopsServiceImpl(JenkinsService jenkinsService, @Qualifier("devops-signal") Set<String> devopsSignal) {
        this.jenkinsService = jenkinsService;
        this.devopsSignal = devopsSignal;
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
        devopsSignal.remove(projectName);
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
        return Restful.builder().msg("[" + projectName + "]未发布").build();
    }
}
