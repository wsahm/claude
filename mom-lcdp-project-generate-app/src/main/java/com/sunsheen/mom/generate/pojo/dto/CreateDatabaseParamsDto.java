package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

import java.util.List;

/**
 * 创建数据库表的参数
 * @author ws
 */
@Data
public class CreateDatabaseParamsDto {
    private String persistenceUnit;
    private String tableName;
    private List<Field> fields;
    private String tableId;
    /**
     * 所属场景单元编码
     */
    private String code;
    private String projectName;
    /**
     * 子表
     */
    private List<CreateDatabaseParamsDto> fromTables;

    @Data
    public static class Field {
        private String name;
        private String type;
        private String description;
        private String isRequire;
        private String length;
        private String componentType;
        private Integer precision;
    }
}