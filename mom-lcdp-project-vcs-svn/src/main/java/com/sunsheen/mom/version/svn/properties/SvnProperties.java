package com.sunsheen.mom.version.svn.properties;

import java.io.File;

import javax.annotation.PostConstruct;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Getter;
import lombok.Setter;
/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type SvnProperties
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mom.project.version.svn")
public class SvnProperties {
	private static final String END = "/";
    private String baseUrl;

    private String baseLocalPath;

    private String username;

    private String password;

    @PostConstruct
    public void validate() {
        if (CharSequenceUtil.isEmpty(baseUrl) || CharSequenceUtil.isEmpty(baseLocalPath) || CharSequenceUtil.isEmpty(username) || CharSequenceUtil.isEmpty(password)) {
            throw new IllegalArgumentException("请检查SVN必要配置[mom.project.version.svn.baseUrl," +
                    "mom.project.version.svn.baseLocalPath,mom.project.version.svn.username," +
                    "mom.project.version.svn.password]");
        }
        if (!baseUrl.endsWith(END)) {
            baseUrl = baseUrl + END;
        }
        if (!baseLocalPath.endsWith(File.separator)) {
            baseLocalPath = baseLocalPath + File.separator;
        }
    }
}
