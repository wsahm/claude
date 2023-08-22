package com.sunsheen.mom.generate;

import com.sunsheen.jfids.das.registry.client.annotation.EnableRegistryClient;
import com.sunsheen.mom.generate.config.FeignConfig;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type Bootstrap
 */
@SpringBootApplication
//@EnableRegistryClient
@EnableConfigurationProperties({GlobalProperties.class})
@EnableFeignClients(defaultConfiguration = FeignConfig.class)
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}