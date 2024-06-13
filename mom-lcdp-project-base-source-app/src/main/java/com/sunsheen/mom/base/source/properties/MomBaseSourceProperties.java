/**
 *
 */
package com.sunsheen.mom.base.source.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * @author zhengfan
 * @date 2024年4月28日
 */
@Component
@ConfigurationProperties(prefix = "mom")
@Data
public class MomBaseSourceProperties {

    private String basePath;
    private String uploadPath;
    private Gateway gateway;
    private Iam iam;
    private Tmp tmp;
    private Memory memory;
    private Minio minio;

    @Data
    public static class Tmp {
        private String downPath;
        private String analysisPath;
    }

    @Data
    public static class Gateway {
        private String url;
    }

    @Data
    public static class Iam {
        private String url;
    }

    @Data
    public static class Minio {
        private String url;
        private String accessKey;
        private String secretKey;
    }

    enum Memory {
        DISK,
        MINIO
    }

}
