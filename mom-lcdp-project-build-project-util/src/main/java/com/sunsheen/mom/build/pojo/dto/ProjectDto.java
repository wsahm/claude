package com.sunsheen.mom.buildutil.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ProjectDto {
    /**
     * 项目名称
     */
    @Schema(description = "项目名称")
    private String projectName;
    /**
     * 项目别名
     */
    @Schema(description = "项目别名")
    private String projectAsName;
    /**
     * 项目类型，0 MOM平台项目，1 新建的项目
     */
    @Schema(description = "项目类型，0 MOM平台项目，1 新建的项目")
    private String type;
}
