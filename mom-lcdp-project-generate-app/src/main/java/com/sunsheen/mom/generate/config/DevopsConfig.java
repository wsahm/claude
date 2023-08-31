package com.sunsheen.mom.generate.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class DevopsConfig {

    /**
     * 初始化部署信号的集合
     *
     * @return
     */
    @Bean("devops-signal")
    public Set<String> initDevopsSignal() {
        return new HashSet<>();
    }
}
