package com.sunsheen.mom.generate.config;

import com.sunsheen.mom.generate.properties.GlobalProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class FileServerConfig implements WebMvcConfigurer {


    private final GlobalProperties globalProperties;

    public FileServerConfig(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/" + globalProperties.getFileServer().FILE_SERVER_CONTEXT + "/**")
                .addResourceLocations("file:" + globalProperties.getFileServer()
                        .getStorePath(globalProperties.getFileServer().BUCKET));
    }


}
