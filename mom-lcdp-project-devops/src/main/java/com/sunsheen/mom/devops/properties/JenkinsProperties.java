package com.sunsheen.mom.devops.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = JenkinsProperties.PREFIX)
public class JenkinsProperties {

    public final static String PREFIX = "mom.jenkins";

    private String url;

    private String username;

    private String token;

    private Params params;

    @Data
    public static class Params {

        private String appTypeId;

        private String appTypeName;

        private String mavenRepositoryUrl;

        private String mavenRepositoryId;

        private String gitCredentialsId;

        private String registryUrl;

        private String jdk;
        /**
         * 工程创建在那个视图下
         */
        private String viewName;
    }

}
