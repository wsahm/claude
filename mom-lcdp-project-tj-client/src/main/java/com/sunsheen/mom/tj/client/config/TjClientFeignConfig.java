package com.sunsheen.mom.tj.client.config;

import com.sunsheen.mom.tj.client.interceptor.CookieInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * feign 配置类
 * @author ws
 */
@Configuration
public class TjClientFeignConfig {
    @Bean
    public CookieInterceptor cookieInterceptor() {
        return new CookieInterceptor();
    }
}