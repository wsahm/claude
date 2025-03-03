/**
 *
 */
package com.sunsheen.mom.version.gogs.config;

import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import feign.*;
import feign.auth.BasicAuthRequestInterceptor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;

import java.io.IOException;

/**
 * @author zhengfan
 * @date 2025年2月25日
 */
public class GogsApiConfig {
    private final String username;

    private final String password;

    public GogsApiConfig(GogsProperties gogsProperties) {
        this.username = gogsProperties.getUsername();
        this.password = gogsProperties.getPassword();
    }

    @Bean
    public BasicAuthRequestInterceptor basicAuthRequestInterceptor() {
        return new BasicAuthRequestInterceptor(username, password);
    }

    @Bean
    public Feign.Builder gogsFeignBuilder() {
        Client client = new Client.Default(null, null) {
            @Override
            public Response execute(Request request, Request.Options options) throws IOException {
                return super.execute(request, options);
            }
        };
        return Feign.builder()
                .client(client)
                .logger(new Logger.ErrorLogger())
                .requestInterceptor(basicAuthRequestInterceptor())
                .logLevel(Logger.Level.BASIC);
    }
}
