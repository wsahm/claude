package com.sunsheen.mom.base.source.config;

import com.sunsheen.mom.base.source.dao.handler.ListStringTypeHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisConfiguration {
    @Bean
    public ListStringTypeHandler listStringTypeHandler() {
        return new ListStringTypeHandler();
    }
}
