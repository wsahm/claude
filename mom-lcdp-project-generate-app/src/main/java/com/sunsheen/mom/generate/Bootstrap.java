package com.sunsheen.mom.generate;

import com.sunsheen.mom.version.gogs.config.GogsConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.sunsheen.jfids.das.registry.client.annotation.EnableRegistryClient;
import com.sunsheen.mom.generate.config.FeignConfig;
import com.sunsheen.mom.generate.properties.GlobalProperties;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type Bootstrap
 */
//@SpringBootApplication(scanBasePackageClasses = {GogsConfig.class}, scanBasePackages = {"com.sunsheen"})
@SpringBootApplication
@EnableRegistryClient
@EnableConfigurationProperties({GlobalProperties.class})
@EnableFeignClients(defaultConfiguration = FeignConfig.class)
@EnableScheduling

public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}