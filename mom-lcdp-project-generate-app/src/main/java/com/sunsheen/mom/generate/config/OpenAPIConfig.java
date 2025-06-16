package com.sunsheen.mom.generate.config;

import io.swagger.v3.oas.models.media.StringSchema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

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

    @Bean
    public OpenApiCustomizer openApiCustomizer() {
        return openApi -> {
            // 自定义UI界面设置
            openApi.getPaths().forEach((path, pathItem) ->
                    pathItem.readOperations().forEach(operation -> {
                        // 为所有操作添加示例请求头
                        operation.addParametersItem(new io.swagger.v3.oas.models.parameters.Parameter()
                                .name("das-access-token")
                                .in("header")
                                .description("token")
                                .required(false)
                                .schema(new StringSchema()));
                        operation.addParametersItem(new io.swagger.v3.oas.models.parameters.Parameter()
                                .name("das-access-refresh-token")
                                .in("header")
                                .description("用于刷新的token")
                                .required(false)
                                .schema(new StringSchema()));
                    }));
        };
    }
}