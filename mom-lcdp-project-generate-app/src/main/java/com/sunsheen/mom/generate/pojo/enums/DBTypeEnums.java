package com.sunsheen.mom.generate.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
@AllArgsConstructor
public enum DBTypeEnums {
    MYSQL("mysql", "mysql", "com.mysql.cj.jdbc.Driver", "jdbc:mysql://%s:%s/%s?useUnicode=true&characterEncoding=UTF-8", "MySQLDialect"),
    ORACLE("oracle", "oracle", "oracle.jdbc.OracleDriver", "jdbc:oracle:thin:@//%s:%s/%s", "OracleDialect"),
    SQLSERVER("mssql", "sqlserver", "com.microsoft.sqlserver.jdbc", "jdbc:sqlserver://%s:%s;database=%s", "SQLServerDialect"),
    MARIADB("mariadb", "mariadb", "org.mariadb.jdbc.Driver", "jdbc:mariadb://%s:%s/%s", "MariaDBDialect"),
    GAUSS("gauss", "gauss", "org.postgresql.Driver", "jdbc:postgresql://%s:%s/%s", "PostgreSQLDialect"),
    DM("dm", "达梦", "dm.jdbc.driver.DmDriver", "jdbc:dm://%s:%s/%s?zeroDateTimeBehavior=convertToNull&useUnicode=true&characterEncoding=utf-8", "DmDialect"),
    KING_BASE_ES("kingbaseEs", "人大金仓", "com.kingbase8.Driver", "jdbc:kingbase8://%s:%s/%s", "PostgreSQLDialect"),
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

    public static DBTypeEnums getByDialect(String dialect) {
        return Arrays.stream(DBTypeEnums.values())
                .filter(e -> e.dialect.equalsIgnoreCase(dialect))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效的Dialect：" + dialect));
    }

    public static DbConfig extractFromJdbcUrl(String dialect, String jdbcUrl) {
        DBTypeEnums dbType = getByDialect(dialect);
        String template = dbType.getUrl();
        // 获取三个占位符的位置索引
        int firstIndex = template.indexOf("%s");
        int secondIndex = template.indexOf("%s", firstIndex + 2);
        int thirdIndex = template.indexOf("%s", secondIndex + 2);

        // 从模板中提取三段关键分隔符
        String prefix = template.substring(0, firstIndex);
        String suffix1 = template.substring(firstIndex + 2, secondIndex);
        String suffix2 = template.substring(secondIndex + 2, thirdIndex);

        // 构造正则表达式(关键部分进行转义)
        String regex = "^" + Pattern.quote(prefix)
                + "([^?;:/']+)"  // 第1组 - host
                + Pattern.quote(suffix1)
                + "([^?;:/']+)"  // 第2组 - port
                + Pattern.quote(suffix2)
                + "([^?;:/']+)"  // 第3组 - database
                + ".*";           // 忽略后续参数

        Matcher matcher = Pattern.compile(regex).matcher(jdbcUrl);
        if (matcher.find() && matcher.groupCount() >= 3) {
            DbConfig dbConfig = new DbConfig();
            dbConfig.setHost(matcher.group(1));
            dbConfig.setPort(matcher.group(2));
            dbConfig.setDbName(matcher.group(3));
            return dbConfig;
        } else {
            throw new IllegalArgumentException("URL格式不匹配: " + jdbcUrl + "\n模板: " + template);
        }
    }
}
