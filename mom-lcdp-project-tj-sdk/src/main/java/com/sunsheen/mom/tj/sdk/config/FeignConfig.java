package com.sunsheen.mom.tj.sdk.config;

import com.sunsheen.mom.tj.sdk.interceptor.CookieInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * feign 配置类
 * @author ws
 */
@Configuration
public class FeignConfig {
    @Bean
    public CookieInterceptor cookieInterceptor() {
        return new CookieInterceptor();
    }
}