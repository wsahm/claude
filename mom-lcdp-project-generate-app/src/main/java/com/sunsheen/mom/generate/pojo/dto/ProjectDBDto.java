package com.sunsheen.mom.generate.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 项目数据库信息
 * @author ws
 */
@Data
public class ProjectDBDto {
    /**
     * 数据库名
     */
    @Schema(title = "数据库名")
    private String name;
    /**
     * 数据库标识
     */
    @Schema(title = "数据库标识")
    private String code;
}
