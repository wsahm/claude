package com.sunsheen.mom.base.source.config;

import com.sunsheen.mom.common.utils.TokenUtil;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor headerInterceptor() {
        return requestTemplate -> {
            requestTemplate.header("das-access-token", TokenUtil.getToken());
        };
    }
}
