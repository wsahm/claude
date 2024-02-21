package com.sunsheen.mom.generate.pojo.metadata.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class BaseMetadata {

    @Schema(description = "项目名称-英文名称")
    private String projectName;

    @Schema(description = "项目名称-汉语名称")
    private String projectAsName;

    @Schema(description = "工程模式")
    private String projectMode;

    @Schema(description = "描述")
    private String description;
}
