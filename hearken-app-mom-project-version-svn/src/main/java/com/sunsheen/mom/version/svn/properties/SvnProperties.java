package com.sunsheen.mom.version.svn.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mom.project.version.svn")
public class SvnProperties {

    private String baseUrl;

    private String baseLocalPath;

    private String username;

    private String password;

}
