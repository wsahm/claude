package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.enums.DBType;
import com.sunsheen.mom.generate.pojo.enums.ServiceVersion;
import lombok.Data;

@Data
public class DbConfigV2 {
    private String host;
    private String port;
    private String username;
    private String password;
    /**
     * 数据库类型
     */
    private DBType type;
    /**
     * 数据源名称
     */
    private String dataName;
    /**
     * 数据库名称
     */
    private String dbName;
    /**
     * 服务版本，0.3或者0.4
     */
    private ServiceVersion serviceVersion;
}
