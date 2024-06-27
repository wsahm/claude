package com.sunsheen.mom.version.gogs.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhengfan
 * @Date 2023年5月
 * @Type GogsConfig
 */
@Configuration
@ComponentScan(basePackages = "com.sunsheen.mom.version.gogs")
@EnableFeignClients("com.sunsheen.mom.version.gogs.api")
@ConditionalOnProperty(name = "mom.vcs.gogs.url")
public class GogsConfig {

}
