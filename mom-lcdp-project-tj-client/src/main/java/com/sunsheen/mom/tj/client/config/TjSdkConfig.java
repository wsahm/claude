package com.sunsheen.mom.tj.client.config;

import com.sunsheen.mom.tj.client.properties.TjProperties;
import com.sunsheen.mom.tj.client.service.TjSystemService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 宁夏应急 SDK 配置
 * @author ws
 */
@Slf4j
@Configuration
@ComponentScan(basePackages = "com.sunsheen.mom.tj.client")
@EnableFeignClients("com.sunsheen.mom.tj.client.api")
@EnableConfigurationProperties(TjProperties.class)
public class TjSdkConfig {
    @Resource
    private TjSystemService tjSystemService;
    /**
     * 启动时登录系统
     */
    @PostConstruct
    public void init() {
        try {
            tjSystemService.login();
        }catch (Throwable e) {
            e.printStackTrace();
            log.error("宁夏应急系统登录失败，{}", e.getMessage());
        }

    }
}
