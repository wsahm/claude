package com.sunsheen.mom.skywalking.expand.config;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

@Configuration
@AutoConfigureOrder(Ordered.HIGHEST_PRECEDENCE)
public class LoggingAutoConfiguration {
    
    @Bean
    public LoggerContext loggerContext() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        
        // 加载基础日志配置
        try {
            JoranConfigurator configurator = new JoranConfigurator();
            configurator.setContext(context);
            context.reset();
            
            // 加载基础配置
            Resource baseConfig = new ClassPathResource("logback-sky-log-base.xml");
            configurator.doConfigure(baseConfig.getInputStream());
            
            // 添加标记，防止重复加载
            context.putObject("BASE_LOGGING_CONFIG_LOADED", true);
        } catch (Exception e) {
            // 优雅处理配置错误
            System.err.println("Failed to load base logging configuration: " + e.getMessage());
        }
        
        return context;
    }
}