package com.sunsheen.mom.devops.config;

import com.offbytwo.jenkins.JenkinsServer;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.net.URI;
import java.net.URISyntaxException;

@Configuration
public class JenkinsServerConfig {

    private final JenkinsProperties jenkinsProperties;

    public JenkinsServerConfig(JenkinsProperties jenkinsProperties) {
        this.jenkinsProperties = jenkinsProperties;
    }

    @Bean
    public JenkinsServer initJenkinsServer() throws URISyntaxException {
        String url = jenkinsProperties.getUrl();
        String username = jenkinsProperties.getUsername();
        String password = jenkinsProperties.getPassword();
        return new JenkinsServer(new URI(url), username, password);
    }

}
