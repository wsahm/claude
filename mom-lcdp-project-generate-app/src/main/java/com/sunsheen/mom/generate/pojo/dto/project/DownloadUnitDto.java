package com.sunsheen.mom.generate.pojo.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class DownloadUnitDto {
    @Schema(title = "项目名")
    private String projectName;
    @Schema(title = "资源id")
    private String unitId;
    @Schema(title = "父级场景编码")
    private String parentCode;
    @Schema(title = "名称")
    private String name;
    @Schema(title = "描述")
    private String describe;
}
