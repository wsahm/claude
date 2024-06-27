package com.sunsheen.mom.generate.task;

import cn.hutool.core.util.ObjectUtil;
import com.sunsheen.mom.generate.api.BaseServiceApi;
import com.sunsheen.mom.generate.api.MomTaskPanelApi;
import com.sunsheen.mom.generate.api.PmApi;
import com.sunsheen.mom.generate.controller.FileController;
import com.sunsheen.mom.generate.pojo.enums.HealthEnums;
import com.sunsheen.mom.generate.pojo.metadata.HealthMetadata;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Vector;

@Component
public class HealthTask {

    private final Vector<HealthMetadata> healthVector;
    private final PmApi pmApi;
    private final BaseServiceApi baseServiceApi;
    private final MomTaskPanelApi momTaskPanelApi;


    private final Logger logger = LoggerFactory.getLogger(FileController.class);

    public HealthTask(@Nullable PmApi pmApi,
                      @Nullable BaseServiceApi baseServiceApi,
                      @Nullable MomTaskPanelApi momTaskPanelApi,
                      @Qualifier("health") Vector<HealthMetadata> healthVector) {
        this.pmApi = pmApi;
        this.baseServiceApi = baseServiceApi;
        this.momTaskPanelApi = momTaskPanelApi;
        this.healthVector = healthVector;
    }

    @Scheduled(fixedRate = 10 * 1000)
    public void pmHealth() {
        try {
            if (ObjectUtil.isEmpty(pmApi)) {
                return;
            }
            pmApi.health();
            health(HealthEnums.PM.name());
        } catch (FeignException e) {
            error(e, HealthEnums.PM.name());
        }
    }

    @Scheduled(fixedRate = 10 * 1000)
    public void baseServiceHealth() {
        try {
            if (ObjectUtil.isEmpty(baseServiceApi)) {
                return;
            }
            baseServiceApi.health();
            health(HealthEnums.BASE_SERVICE.name());
        } catch (FeignException e) {
            error(e, HealthEnums.BASE_SERVICE.name());
        }
    }

    @Scheduled(fixedRate = 10 * 1000)
    public void momTaskHealth() {
        try {
            if (ObjectUtil.isEmpty(momTaskPanelApi)) {
                return;
            }
            momTaskPanelApi.health();
            health(HealthEnums.TASK_PANEL.name());
        } catch (FeignException e) {
            error(e, HealthEnums.TASK_PANEL.name());
        }
    }

    private void error(FeignException e, String appCode) {
        for (HealthMetadata healthMetadata : healthVector) {
            if (appCode.equals(healthMetadata.getCode())) {
                healthMetadata.setHealth(false);
            }
        }
        logger.error("[" + HealthEnums.valueOf(appCode).getValue() + "]系统状态码:" + e.status());
    }

    private void health(String appCode) {
        for (HealthMetadata healthMetadata : healthVector) {
            if (appCode.equals(healthMetadata.getCode())) {
                healthMetadata.setHealth(true);
            }
        }
    }


}
