package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface DevopsService {

    Restful build(String projectName);

    Restful appStart(String projectName, String appId);

    Restful addSignal(String projectName);

    Restful devopsState(String projectName);

    SseEmitter getJobConsole(String projectName);
}
