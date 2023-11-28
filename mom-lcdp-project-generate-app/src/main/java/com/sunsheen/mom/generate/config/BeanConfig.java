package com.sunsheen.mom.generate.config;

import com.sunsheen.mom.generate.properties.GlobalProperties;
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
public class BeanConfig {

    private final GlobalProperties globalProperties;

    public BeanConfig(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Bean
    public OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("MOM")
                        .description("MOM-工程管理")
                        .version("v0.0.1"));
    }

    @Bean("root-path")
    public String initRootPath() {
        return globalProperties.getProject().getRootPath();
    }
}