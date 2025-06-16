package com.sunsheen.mom.system.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhengfan
 * @Date 2023年5月
 * @Type GogsConfig
 */
@Configuration
@ComponentScan(basePackages = "com.sunsheen.mom.system")
@EnableFeignClients("com.sunsheen.mom.system.api")
public class IamSystemImplConfig {

}
