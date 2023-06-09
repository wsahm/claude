/**
 *
 */
package com.sunsheen.mom.generate.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mom.project")
public class GenerateProperties {

    private String rootPath;

}
