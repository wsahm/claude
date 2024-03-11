package com.sunsheen.mom.generate.config;

import com.sunsheen.mom.generate.annotation.CheckHealth;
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
                        .description("MOM-工程管理")
                        .version("v0.0.1"));
    }
}