package com.sunsheen.mom.generate.config;

import com.sunsheen.mom.generate.constants.GlobalConstants;
import com.sunsheen.mom.generate.properties.FileServerProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class FileServerConfig implements WebMvcConfigurer {


    private final FileServerProperties fileServerProperties;

    public FileServerConfig(FileServerProperties fileServerProperties) {
        this.fileServerProperties = fileServerProperties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/" + GlobalConstants.FILE_SERVER_CONTEXT + "/**")
                .addResourceLocations("file:" + fileServerProperties.getStorePath(fileServerProperties.BUCKET));
    }


}
