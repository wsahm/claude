package com.sunsheen.mom.tj.sdk.config;

import com.sunsheen.mom.tj.sdk.interceptor.CookieInterceptor;
import com.sunsheen.mom.tj.sdk.manager.SessionManager;
import com.sunsheen.mom.tj.sdk.properties.TjProperties;
import com.sunsheen.mom.tj.sdk.service.TjSystemService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 宁夏应急 SDK 配置
 * @author ws
 */
@Configuration
@ComponentScan(basePackages = "com.sunsheen.mom.tj.sdk")
@EnableFeignClients("com.sunsheen.mom.tj.sdk.api")
@EnableConfigurationProperties(TjProperties.class)
public class TjSdkConfig {
    @Resource
    private TjSystemService tjSystemService;
    /**
     * 启动时登录系统
     */
    @PostConstruct
    public void init() {
        tjSystemService.login();
    }
}
