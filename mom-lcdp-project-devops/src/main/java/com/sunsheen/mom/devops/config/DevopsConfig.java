package com.sunsheen.mom.devops.config;

import com.sunsheen.mom.devops.properties.JenkinsProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.sunsheen.mom.devops")
@EnableConfigurationProperties({JenkinsProperties.class})
public class DevopsConfig {
}
