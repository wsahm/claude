package com.sunsheen.mom.generate.task;

import com.sunsheen.mom.generate.api.BaseServiceApi;
import com.sunsheen.mom.generate.api.MomTaskPanelApi;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.controller.FileController;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HealthTask {
    private final PmApi pmApi;
    private final BaseServiceApi baseServiceApi;
    private final MomTaskPanelApi momTaskPanelApi;

    private final Logger logger = LoggerFactory.getLogger(FileController.class);

    public HealthTask(PmApi pmApi, BaseServiceApi baseServiceApi, MomTaskPanelApi momTaskPanelApi) {
        this.pmApi = pmApi;
        this.baseServiceApi = baseServiceApi;
        this.momTaskPanelApi = momTaskPanelApi;
    }

    @Scheduled(fixedRate = 10 * 1000)
    public void health() {
        ResponseEntity<Object> pm = pmApi.health();
        printLog(pm, "PM");
        ResponseEntity<Object> baseService = baseServiceApi.health();
        printLog(baseService, "BASE-SERVICE");
        ResponseEntity<Object> momTask = momTaskPanelApi.health();
        printLog(momTask, "TASK-PANEL");
    }


    private void printLog(ResponseEntity<Object> responseEntity, String appName) {
        if (!responseEntity.getStatusCode().is2xxSuccessful()) {
            logger.error("[" + appName + "]系统状态码:" + responseEntity.getStatusCode().value());
        } else {
            logger.debug("[" + appName + "]系统状态码:" + responseEntity.getStatusCode().value());
        }
    }


}
