package com.sunsheen.mom.generate.task;

import com.sunsheen.mom.generate.api.BaseServiceApi;
import com.sunsheen.mom.generate.api.MomTaskPanelApi;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.controller.FileController;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class HealthTask {

    private final ConcurrentHashMap<String, Boolean> healthMap;
    private final PmApi pmApi;
    private final BaseServiceApi baseServiceApi;
    private final MomTaskPanelApi momTaskPanelApi;


    private final Logger logger = LoggerFactory.getLogger(FileController.class);

    public HealthTask(PmApi pmApi, BaseServiceApi baseServiceApi, MomTaskPanelApi momTaskPanelApi,
                      @Qualifier("health") ConcurrentHashMap<String, Boolean> healthMap) {
        this.pmApi = pmApi;
        this.baseServiceApi = baseServiceApi;
        this.momTaskPanelApi = momTaskPanelApi;
        this.healthMap = healthMap;
    }

    @Scheduled(fixedRate = 10 * 1000)
    public void pmHealth() {
        try {
            pmApi.health();
            healthMap.put(ProjectConstants.APP_NAME_PM, true);
        } catch (FeignException e) {
            printLog(e, ProjectConstants.APP_NAME_PM);
        }
    }

    @Scheduled(fixedRate = 10 * 1000)
    public void baseServiceHealth() {
        try {
            baseServiceApi.health();
            healthMap.put(ProjectConstants.APP_NAME_BASE_SERVICE, true);
        } catch (FeignException e) {
            printLog(e, ProjectConstants.APP_NAME_BASE_SERVICE);
        }
    }

    @Scheduled(fixedRate = 10 * 1000)
    public void momTaskHealth() {
        try {
            momTaskPanelApi.health();
            healthMap.put(ProjectConstants.APP_NAME_TASK_PANEL, true);
        } catch (FeignException e) {
            printLog(e, ProjectConstants.APP_NAME_TASK_PANEL);
        }
    }

    private void printLog(FeignException e, String appName) {
        healthMap.put(appName, false);
        logger.error("[" + appName + "]系统状态码:" + e.status());
    }


}
