/**
 *
 */
package com.sunsheen.mom.version.gogs.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/**
 * @author zhengfan
 * @Date 2023年5月29日
 * @Type Version
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mom.project.version.git")
public class GogsProperties {

    private String local;

    private String remote;

    private String username;

    private String password;

}
