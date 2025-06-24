package com.sunsheen.mom.generate.pojo.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddDto {

    @Schema(title = "父级物质编码")
    private String parentCode;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "物质编码")
    private String code;

    @Schema(title = "中文名称")
    private String name;

    @Schema(title = "描述")
    private String describe;

    @Schema(title = "创建人")
    private String creator;
}
