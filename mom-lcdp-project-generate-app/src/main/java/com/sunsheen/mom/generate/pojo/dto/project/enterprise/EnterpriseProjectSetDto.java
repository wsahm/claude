package com.sunsheen.mom.generate.pojo.dto.project.enterprise;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 企业项目集 DTO
 */
@Data
@Schema(description = "企业项目集传输对象")
public class EnterpriseProjectSetDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "项目集ID")
    private String id;

    @Schema(description = "项目集名称", required = true)
    private String name;

    @Schema(description = "父级项目集ID 没有上一级则为null")
    private String parent;
}