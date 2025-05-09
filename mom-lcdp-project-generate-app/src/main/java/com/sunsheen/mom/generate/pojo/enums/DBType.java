package com.sunsheen.mom.generate.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum DBType {
    MYSQL("mysql", "mysql", "com.mysql.cj.jdbc.Driver", "jdbc:mysql://%s:%s/%s?useUnicode=true&characterEncoding=UTF-8", "MySQLDialect"),
    ORACLE("oracle", "oracle", "oracle.jdbc.OracleDriver", "jdbc:oracle:thin:@//%s:%s/%s", "OracleDialect"),
    SQLSERVER("sqlserver", "sqlserver", "com.microsoft.sqlserver.jdbc", "jdbc:sqlserver://%s:%s;database=%s", "SQLServerDialect"),
    POSTGRESQL("postgresql", "postgresql", "org.postgresql.Driver", "jdbc:postgresql://%s:%s/%s", "PostgreSQLDialect");
    private final String type;
    private final String name;
    /**
     * 数据库驱动类
     */
    private final String driverClassName;
    /**
     * 数据库连接URL模板
     */
    private final String url;
    /**
     * 数据库方言
     */
    private final String dialect;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static DBType fromCode(String type) {
        return Arrays.stream(DBType.values())
                .filter(e -> e.type.equalsIgnoreCase(type))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效的数据库类型：" + type));
    }

    @JsonValue
    public String getType() {
        return type;
    }
}
