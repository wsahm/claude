package com.sunsheen.mom.task.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
/**
 * 
 * @author xiagnwei,zhengfan
 * @Type MyWebMvcConfig
 */
@Configuration
public class MyWebMvcConfig implements WebMvcConfigurer {
    @Value("${file.uploadFolder:\"\"}")
    private String uploadFolder;
    /**
     * 配置跨域
     */
//    @Override
//    public void addCorsMappings(CorsRegistry registry) {
//        registry.addMapping("/**")
//                .allowedHeaders("*")
//                .allowedMethods("*")
//                .maxAge(1800)
//                .allowedOrigins("*");
//    }
    /**
     * 配置映射路径
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //registry.addResourceHandler("/upload/**").addResourceLocations("file:"  +"/home/data/mom/img/");
        registry.addResourceHandler("/upload/**").addResourceLocations("file:"  +uploadFolder);
    }
}
