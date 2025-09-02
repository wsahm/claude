package com.sunsheen.mom.design.config;

import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.buider.impl.TemplateBasedDrawioBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DrawioConfig {

    // 配置Freemarker模板引擎
    @Bean
    public freemarker.template.Configuration freemarkerConfig() {
        freemarker.template.Configuration config = new freemarker.template.Configuration(freemarker.template.Configuration.VERSION_2_3_30);
        try {
            // 设置模板文件所在路径（resources/templates目录）
            config.setClassForTemplateLoading(this.getClass(), "/template");
            config.setDefaultEncoding("UTF-8");
            return config;
        } catch (Exception e) {
            throw new RuntimeException("初始化Freemarker配置失败", e);
        }
    }

    // 配置Drawio构建器
    @Bean
    public DrawioBuilder drawioBuilder(freemarker.template.Configuration freemarkerConfig) {
        return new TemplateBasedDrawioBuilder(freemarkerConfig);
    }
}
