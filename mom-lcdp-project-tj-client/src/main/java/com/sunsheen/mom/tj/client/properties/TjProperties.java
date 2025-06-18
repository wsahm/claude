package com.sunsheen.mom.tj.client.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 宁夏应急后端连接配置
 * @author ws
 */
@Data
@ConfigurationProperties(prefix = "mom.tj")
public class TjProperties {
    private String url;
    private String username;
    /**
     * 加密后的密码
     */
    private String password;
    /**
     * 所属专题
     */
    private String special;
}
