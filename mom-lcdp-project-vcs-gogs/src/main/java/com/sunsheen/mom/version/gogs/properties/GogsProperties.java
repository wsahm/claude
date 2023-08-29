/**
 *
 */
package com.sunsheen.mom.version.gogs.properties;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;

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
    private static final String END = "/";

    private String baseUrl;

    private String baseApi;

    private String baseLocalPath;

    private String baseGogsUrl;

    private String username;

    private String password;

    private String token;


    @PostConstruct
    public void validate() {
//        if (CharSequenceUtil.isEmpty(baseUrl) || CharSequenceUtil.isEmpty(baseLocalPath) || CharSequenceUtil.isEmpty(username)
//                || CharSequenceUtil.isEmpty(password)) {
//            throw new IllegalArgumentException("请检查Git必要配置[mom.project.version.git.baseUrl,"
//                    + "mom.project.version.git.baseLocalPath,mom.project.version.git.username,"
//                    + "mom.project.version.git.password]");
//        }
//        if (!baseUrl.endsWith(END)) {
//            baseUrl += END;
//        }
//        if (!baseLocalPath.endsWith(File.separator)) {
//            baseLocalPath += File.separator;
//        }
//        if (!baseApi.endsWith(END)) {
//            baseApi += END;
//        }
    }
}
