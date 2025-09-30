package com.sunsheen.mom.design;

import com.sunsheen.jfids.das.spring.common.annotation.EnableRegistryClient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableRegistryClient
@EnableScheduling
@ServletComponentScan(basePackages = "com.sunsheen.mom")
@EnableFeignClients
@EnableAspectJAutoProxy
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}