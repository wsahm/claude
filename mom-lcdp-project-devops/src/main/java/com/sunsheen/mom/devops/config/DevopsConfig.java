package com.sunsheen.mom.devops.config;

import com.sunsheen.mom.devops.properties.JenkinsProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.sunsheen.mom.devops")
@EnableConfigurationProperties({JenkinsProperties.class})
@EnableFeignClients("com.sunsheen.mom.devops.api")
@ConditionalOnProperty(name = "mom.jenkins.url")
public class DevopsConfig {
}
