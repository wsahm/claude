package com.sunsheen.mom.generate.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectCreateBaseSourceDto {

    @Schema(description = "唯一标识,通过这个可以去资源库下载指定的资源")
    private String id;

    @Schema(description = "磁盘存储名字")
    private String sourceName;

    @Schema(description = "物质编码")
    private String sourceCode;

    @Schema(description = "资源名称-汉语")
    private String asName;

    @Schema(description = "资源版本")
    private String sourceVersion;

    @Schema(description = "资源分类")
    private String sourceType;

    @Schema(description = "是否下载成功")
    private boolean isDownSuccess;

    @Schema(description = "子集")
    private List<ProjectCreateBaseSourceDto> children;

}
