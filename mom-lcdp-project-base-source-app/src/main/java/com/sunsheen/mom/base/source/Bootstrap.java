package com.sunsheen.mom.base.source;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.openfeign.EnableFeignClients;

import com.sunsheen.jfids.das.spring.common.annotation.EnableRegistryClient;

@EnableRegistryClient
@SpringBootApplication
@EnableFeignClients
@ServletComponentScan(basePackages = "com.sunsheen.mom")
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class);
    }
}