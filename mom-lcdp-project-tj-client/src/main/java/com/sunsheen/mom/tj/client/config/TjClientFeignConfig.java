package com.sunsheen.mom.tj.client.config;

import com.sunsheen.mom.tj.client.api.TjApi;
import com.sunsheen.mom.tj.client.interceptor.CookieInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * feign 配置类
 * @author ws
 */
@Configuration
public class TjClientFeignConfig {
    @Bean
    @ConditionalOnBean(TjApi.class)
    public CookieInterceptor cookieInterceptor() {
        return new CookieInterceptor();
    }
}