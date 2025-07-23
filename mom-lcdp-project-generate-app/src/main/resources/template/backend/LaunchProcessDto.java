package com.sunsheen.mom.${package-name}.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class LaunchProcessDto {
    @Schema(name = "流程表单数据")
    private List<TableData> tables;

    @Schema(name = "流程id，和流程key可同时传，同时传流程id优先级高")
    private String processId;
    @Schema(name = "流程key")
    private String processKey;
    /**
     * 流程变量
     */
    @Schema(name = "流程变量")
    private Map<String, Object> variables;
    private Integer skip = 1;

    @Data
    public static class TableData {
        /**
         * 表单名称
         */
        @Schema(name = "表单名称")
        private String name;
        /**
         * 表名
         */
        private String dataId;
        /**
         * 表单数据
         */
        @Schema(name = "表单数据")
        private Object data;
        /**
         * 子表单
         */
        @Schema(name = "子表单")
        private List<TableData> children;
    }
}
