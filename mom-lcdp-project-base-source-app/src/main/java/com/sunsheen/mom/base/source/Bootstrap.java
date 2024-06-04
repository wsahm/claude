package com.sunsheen.mom.base.source;

import com.sunsheen.jfids.das.spring.registry.client.annotation.EnableRegistryClient;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@EnableRegistryClient
@SpringBootApplication
@MapperScan("com.sunsheen.mom.base.source.dao")
@EnableAsync
@EnableTransactionManagement
@EnableFeignClients
public class Bootstrap {
    public static void main(String[] args) {
        SpringApplication.run(Bootstrap.class, args);
    }
}