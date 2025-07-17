package com.sunsheen.mom.${package-name}.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class LaunchProcessDto {
    private String dataId;
    /**
     * 表单数据
     */
    @Schema(name = "表单数据")
    private Object data;

    @Schema(name = "流程id，和流程key可同时传，同时传流程id优先级高")
    private String processId;
    @Schema(name = "流程key")
    private String processKey;
    /**
     * 流程变量
     */
    @Schema(name = "流程变量")
    private Object variables;
    private Integer skip = 1;
}
