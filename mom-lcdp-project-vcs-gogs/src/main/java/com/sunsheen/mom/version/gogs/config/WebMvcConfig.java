/**
 * 
 */
package com.sunsheen.mom.version.gogs.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.sunsheen.mom.version.gogs.interceptor.PermissionInterceptor;

/**
 * @author zhengfan
 * @Date 2023年6月27日
 * @Type WebMvcConfig
 */
@Configuration(value = "git webmvc")
public class WebMvcConfig implements WebMvcConfigurer {
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new PermissionInterceptor()).addPathPatterns("/branch/all");
	}
}
