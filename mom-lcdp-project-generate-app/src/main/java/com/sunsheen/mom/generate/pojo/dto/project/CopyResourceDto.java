package com.sunsheen.mom.generate.pojo.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 复制资源的参数
 * @author ws
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CopyResourceDto {
    @Schema(title = "新资源的物质编码")
    private String code;
    @Schema(title = "要复制的资源物质编码")
    private String copyCode;
    @Schema(title = "项目名")
    private String projectName;
    @Schema(title = "目标项目名，不传就用源项目")
    private String targetProjectName;
    @Schema(title = "新资源的父级")
    private String parentCode;
    @Schema(title = "新资源的名称")
    private String name;
    @Schema(title = "描述")
    private String describe;
    @Schema(title = "创建人")
    private String creator;
}
