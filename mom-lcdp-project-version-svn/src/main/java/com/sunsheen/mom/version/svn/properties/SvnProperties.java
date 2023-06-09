package com.sunsheen.mom.version.svn.properties;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mom.project.version.svn")
public class SvnProperties {

    private String baseUrl;

    private String baseLocalPath;

    private String username;

    private String password;

    @PostConstruct
    public void validate() {
        if (StrUtil.isEmpty(baseUrl) || StrUtil.isEmpty(baseLocalPath) || StrUtil.isEmpty(username) || StrUtil.isEmpty(password)) {
            throw new IllegalArgumentException("请检查SVN必要配置[mom.project.version.svn.baseUrl," +
                    "mom.project.version.svn.baseLocalPath,mom.project.version.svn.username," +
                    "mom.project.version.svn.password]");
        }
        if (!baseUrl.endsWith("/")) {
            baseUrl = baseUrl + "/";
        }
        if (baseLocalPath.endsWith(File.separator)) {
            baseLocalPath = baseLocalPath + File.separator;
        }
    }
}
