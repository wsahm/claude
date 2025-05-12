package com.sunsheen.mom.generate.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum DBTypeEnums {
    MYSQL("mysql", "mysql", "com.mysql.cj.jdbc.Driver", "jdbc:mysql://%s:%s/%s?useUnicode=true&characterEncoding=UTF-8", "MySQLDialect"),
    ORACLE("oracle", "oracle", "oracle.jdbc.OracleDriver", "jdbc:oracle:thin:@//%s:%s/%s", "OracleDialect"),
    SQLSERVER("mssql", "sqlserver", "com.microsoft.sqlserver.jdbc", "jdbc:sqlserver://%s:%s;database=%s", "SQLServerDialect"),
    MARIADB("mariadb", "mariadb", "org.mariadb.jdbc.Driver", "jdbc:mariadb://%s:%s/%s", "MariaDBDialect"),
    GAUSS("gauss", "gauss", "org.postgresql.Driver", "jdbc:postgresql://%s:%s/%s", "PostgreSQLDialect"),
    DM("dm", "达梦", "dm.jdbc.driver.DmDriver", "jdbc:dm://%s:%s/%s?zeroDateTimeBehavior=convertToNull&useUnicode=true&characterEncoding=utf-8", "DmDialect"),
    KING_BASE_ES("kingbaseEs", "人大金仓", "com.kingbase.Driver", "jdbc:kingbase://%s:%s/%s", "PostgreSQLDialect"),
    VAST_BASE("vastbase", "vastbase", "org.postgresql.Driver", "jdbc:postgresql://%s:%s/%s", "PostgreSQLDialect"),
    POSTGRESQL("postgres", "postgresql", "org.postgresql.Driver", "jdbc:postgresql://%s:%s/%s", "PostgreSQLDialect");
    private final String type;
    private final String name;
    /**
     * 数据库驱动类
     */
    private final String driverClassName;
    /**
     * 数据库连接URL模板 有三个参数在模板中使用%s代替，第一个%s为host，第二个%s为port，第三个%s为database
     */
    private final String url;
    /**
     * 数据库方言
     */
    private final String dialect;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static DBTypeEnums fromCode(String type) {
        return Arrays.stream(DBTypeEnums.values())
                .filter(e -> e.type.equalsIgnoreCase(type))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效的数据库类型：" + type));
    }

    @JsonValue
    public String getType() {
        return type;
    }
}
