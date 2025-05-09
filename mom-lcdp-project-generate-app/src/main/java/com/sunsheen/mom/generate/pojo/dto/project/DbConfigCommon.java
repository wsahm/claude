package com.sunsheen.mom.generate.pojo.dto.project;

import lombok.Data;

@Data
public class DbConfigCommon {
    private String driverClassName;
    private String url;
    private String username;
    private String password;
    /**
     * 数据库方言
     */
    private String dialect;
    /**
     * 数据源名称
     */
    private String configName;
}
