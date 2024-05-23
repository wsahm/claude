package com.sunsheen.mom.base.source.config;

import com.sunsheen.mom.base.source.interceptor.AuthenticationInterceptor;
import com.sunsheen.mom.base.source.interceptor.UserContextInterceptor;
import org.springframework.boot.web.embedded.tomcat.TomcatConnectorCustomizer;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author Administrator
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {
    /**
     * @return void || created at 2023/7/5 14:05
     * @author LQ
     * @Describe 拦截器路径配置
     * @params [registry]
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authenticationInterceptor())
                .addPathPatterns("/**");
        registry.addInterceptor(userContextInterceptor()).addPathPatterns("/**");
    }

    /**
     * @return org.springframework.web.servlet.HandlerInterceptor || created at 2023/7/5 14:05
     * @author LQ
     * @Describe 添加自定义拦截器类
     * @params []
     */
    @Bean
    public HandlerInterceptor authenticationInterceptor() {
        return new AuthenticationInterceptor();
    }

    public HandlerInterceptor userContextInterceptor() {
        return new UserContextInterceptor();
    }

    /**
     * @return org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory || created at 2023/7/5 14:06
     * @author LQ
     * @Describe 配置参数特殊符号处理
     * @params []
     */
    @Bean
    public ConfigurableServletWebServerFactory webServerFactory() {
        TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory();
        factory.addConnectorCustomizers((TomcatConnectorCustomizer) connector -> connector.setProperty("relaxedQueryChars", "|{}[]\\"));
        return factory;
    }

    /**
     * @return void || created at 2023/7/5 14:06
     * @author LQ
     * @Describe 跨域配置
     * @params [registry]
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        //设置允许跨域的路径
        registry.addMapping("/**")
                //设置允许跨域请求的域名
                .allowedOriginPatterns("*")
                .allowedMethods("GET, HEAD, POST, PUT, DELETE, TRACE, OPTIONS, PATCH")
                //是否允许证书 不再默认开启
                .allowCredentials(true)
                //设置允许的方法
                .allowedMethods("*")
                //跨域允许时间
                .maxAge(3600);
    }

}