package com.sunsheen.mom.generate.config;

import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class JsonConfig {

    @Resource
    ObjectMapper objectMapper;

    /**
     * 最大字符长度
     */
    @Value("${spring.jackson.max-string-length}")
    private int maxStringLen;

    @PostConstruct
    public void objectMapper() {
        objectMapper.getFactory().setStreamReadConstraints(StreamReadConstraints.builder()
                    .maxStringLength(maxStringLen).build());
    }

}
