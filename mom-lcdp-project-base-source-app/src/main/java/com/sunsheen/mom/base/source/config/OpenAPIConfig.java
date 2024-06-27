package com.sunsheen.mom.base.source.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type SwaggerConfig
 */
@Configuration
public class OpenAPIConfig {
    @Bean
    public OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("MOM")
                        .description("MOM-基础资源库")
                        .version("v0.0.1"));
    }
}