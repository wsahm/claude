package com.sunsheen.mom.generate.config;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class SystemBeanConfig {


    private final GlobalProperties globalProperties;

    public SystemBeanConfig(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Bean("root-path")
    public String initRootPath() {
        return globalProperties.getProject().getRootPath();
    }

    @Bean("health")
    public ConcurrentHashMap<String, Boolean> health() {
        ConcurrentHashMap<String, Boolean> map = new ConcurrentHashMap<>();
        map.put(ProjectConstants.APP_NAME_PM, true);
        map.put(ProjectConstants.APP_NAME_BASE_SERVICE, true);
        map.put(ProjectConstants.APP_NAME_TASK_PANEL, true);
        return map;
    }
}
