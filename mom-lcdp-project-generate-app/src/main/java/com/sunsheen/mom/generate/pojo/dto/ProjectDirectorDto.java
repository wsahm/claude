package com.sunsheen.mom.generate.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectDirectorDto {

    public final static String BIZ_TYPE_SCENE_VALUE = "scene";

    @Schema(description = "目录名称")
    private String name;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "目录归属的业务类型",
            allowableValues = {"domain(域)", "subDomain(子域)", "scene(场景)"})
    private String bizType;

    @Schema(description = "物质编码")
    private String code;

    @Schema(description = "中文名字")
    private String asName;

    @Schema(description = "父文件夹的fullPath")
    private String parentFullPath;
}
