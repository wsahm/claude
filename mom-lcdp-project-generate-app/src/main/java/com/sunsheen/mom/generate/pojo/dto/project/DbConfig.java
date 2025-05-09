package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.enums.DBTypeEnums;
import lombok.Data;

@Data
public class DbConfig {
    private String host;
    private String port;
    private String username;
    private String password;
    /**
     * 数据库类型
     */
    private DBTypeEnums type;
    /**
     * 数据源名称
     */
    private String dataName;
    /**
     * 数据库名称
     */
    private String dbName;
}
