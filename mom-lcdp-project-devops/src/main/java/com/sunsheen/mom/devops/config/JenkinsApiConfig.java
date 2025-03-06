package com.sunsheen.mom.devops.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sunsheen.mom.devops.properties.JenkinsProperties;

import feign.Client;
import feign.Feign;
import feign.Logger;
import feign.Request;
import feign.Response;
import feign.auth.BasicAuthRequestInterceptor;

//@Configuration
public class JenkinsApiConfig {


    private final String username;

    private final String token;

    public JenkinsApiConfig(JenkinsProperties jenkinsProperties) {
        this.username = jenkinsProperties.getUsername();
        this.token = jenkinsProperties.getToken();
    }

    @Bean
    public BasicAuthRequestInterceptor basicAuthRequestInterceptor() {
        return new BasicAuthRequestInterceptor(username, token);
    }

    @Bean
    public Feign.Builder feignBuilder() {
        Client client = new Client.Default(null, null) {
            @Override
            public Response execute(Request request, Request.Options options) throws IOException {
                options = new Request.Options(options.connectTimeoutMillis(), options.readTimeoutMillis(), false); // 禁用重定向
                return super.execute(request, options);
            }
        };
        return Feign.builder()
                .client(client)
                .logger(new Logger.ErrorLogger())
                .logLevel(Logger.Level.BASIC);
    }
}
