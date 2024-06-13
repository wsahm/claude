package com.sunsheen.mom.base.source.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class CommonParameterConfig {
    @Value("${token.loginTokenTime}")
    private long loginTimeout;
    @Value("${redis.expireTime}")
    private long expireTime;
}
