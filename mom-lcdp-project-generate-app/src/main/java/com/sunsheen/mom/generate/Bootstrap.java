package com.sunsheen.mom.generate;

import com.sunsheen.jfids.das.spring.common.annotation.EnableRegistryClient;
import com.sunsheen.mom.generate.config.FeignConfig;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type Bootstrap
 */
@SpringBootApplication
@EnableRegistryClient
@EnableConfigurationProperties({GlobalProperties.class})
@EnableFeignClients(defaultConfiguration = FeignConfig.class)
@EnableScheduling
@ServletComponentScan(basePackages = "com.sunsheen.mom")
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}