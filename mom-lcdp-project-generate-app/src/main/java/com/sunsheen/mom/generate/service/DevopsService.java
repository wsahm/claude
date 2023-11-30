package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.JenkinsParamDto;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface DevopsService {

    Restful build(JenkinsParamDto jenkinsParamDto);

    Restful appStart(String projectName, String appId);

    Restful devopsState(String projectName);

    SseEmitter getJobConsole(String projectName);
    
    Restful<String> getJobConsoleTextUrl(String projectName, String jobNumber);
}
