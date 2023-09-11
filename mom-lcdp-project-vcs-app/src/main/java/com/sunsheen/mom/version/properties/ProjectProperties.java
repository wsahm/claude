package com.sunsheen.mom.version.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "mom.project")
public class ProjectProperties {
    private String rootPath;  
}
