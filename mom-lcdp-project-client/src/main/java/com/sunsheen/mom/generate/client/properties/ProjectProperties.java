/**
 *
 */
package com.sunsheen.mom.generate.client.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author zhengfan
 * @date 2024年4月28日
 */
@Component
@ConfigurationProperties(prefix = "mom")
@Data
public class ProjectProperties {

    private Iam iam;

    private Gateway gateway;

    private Service service;

    @Data
    public static class Iam {

        private String url;

        /**
         * 登录后,重定向的地址
         */
        private String redirect;

        private String defaultPassword;
    }

    @Data
    public static class Gateway {
        private String url;
    }

    @Data
    public static class Service {
        private String url;
        private String contextPath;

    }

}
