package com.sunsheen.mom.generate.pojo.dto.scene.unit;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneUnitCreateDto {

    @Schema(description = "父文件夹的fullPath")
    private String parentFullPath;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "文件名称", description = "物质编码")
    private String name;

    @Schema(title = "中文名称")
    private String asName;

    @Schema(title = "描述")
    private String describe;

    @Schema(title = "创建人ID")
    private String createUserId;
}
