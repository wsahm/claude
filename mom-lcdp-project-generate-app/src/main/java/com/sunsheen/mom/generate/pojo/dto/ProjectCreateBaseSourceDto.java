package com.sunsheen.mom.generate.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectCreateBaseSourceDto {

    @Schema(description = "唯一标识,通过这个可以去资源库下载指定的资源")
    private String uuid;

    @Schema(description = "资源名称-英文")
    private String sourceName;

    @Schema(description = "资源名称-汉语")
    private String sourceAsName;

    @Schema(description = "资源版本")
    private String version;

    @Schema(description = "资源分类")
    private String sourceType;

}
