package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.service.DevopsService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DevopsServiceImpl implements DevopsService {

    private final JenkinsService jenkinsService;

    public DevopsServiceImpl(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Override
    public Restful build(String projectName) {
        Map<String, String> params = new HashMap<>();
        params.put("PROJECT_NAME", projectName);
        return jenkinsService.buildJob(projectName, params);
    }
}
