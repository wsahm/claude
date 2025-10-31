/**
 *
 */
package com.sunsheen.mom.version.gogs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


/**
 * @author zhengfan
 * @Date 2023年5月29日
 * @Type Version
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mom.vcs.gogs")
public class GogsProperties {

    private String url;

    private String username;

    private String password;

    private String token;
    
    private String orgName;

    private Boolean isPrivate = true;

    private String proxyUrl;
}
