package com.sunsheen.mom.generate.properties;

import com.sunsheen.mom.generate.constants.GlobalConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type GenerateProperties
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = GenerateProperties.PREFIX)
public class GenerateProperties {

    public final static String PREFIX = GlobalConstants.PREFIX + ".project";

    private String rootPath;

}
