/**
 *
 */
package com.sunsheen.mom.base.source.properties;

import com.sun.jna.Memory;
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
public class BaseSourceProperties {

    private String basePath;
    private String storagePath;
    private String tmpPath;
    private Gateway gateway;
    private Iam iam;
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

}
