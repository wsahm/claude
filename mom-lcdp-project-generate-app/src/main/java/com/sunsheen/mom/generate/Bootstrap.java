package com.sunsheen.mom.generate;

import com.sunsheen.jfids.das.registry.client.annotation.EnableRegistryClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type Bootstrap
 */
@SpringBootApplication
@EnableRegistryClient
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}