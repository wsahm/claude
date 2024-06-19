package com.sunsheen.mom.navigation;


import com.sunsheen.jfids.das.spring.registry.client.annotation.EnableRegistryClient;
import com.sunsheen.jfids.das.spring.registry.client.annotation.iam.EnableIAMClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 门户应用
 */
@EnableRegistryClient
@SpringBootApplication
@EnableFeignClients
@EnableIAMClient
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}
