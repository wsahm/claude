package com.sunsheen.mom.${package-name}.config;

import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor headerInterceptor() {
        return requestTemplate -> {
            requestTemplate.header("das-access-token", JWTUtil.getToken());
        };
    }
}
