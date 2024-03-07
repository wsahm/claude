package com.sunsheen.mom.generate;

import com.sunsheen.jfids.das.registry.client.core.annotation.EnableRegistryClient;
import com.sunsheen.mom.generate.config.FeignConfig;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type Bootstrap
 */
//@EnableDubbo(scanBasePackages = {"com.sunsheen.jfids.das.spring.registry.client"})
@SpringBootApplication
@EnableRegistryClient
@EnableConfigurationProperties({GlobalProperties.class})
@EnableFeignClients(basePackages = {"com.sunsheen.mom.generate.api"}, defaultConfiguration = FeignConfig.class)
@EnableScheduling
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}