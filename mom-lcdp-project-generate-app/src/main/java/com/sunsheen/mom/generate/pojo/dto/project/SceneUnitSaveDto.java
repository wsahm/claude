package com.sunsheen.mom.generate.pojo.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneUnitSaveDto {

    @Schema(title = "场景单元的ID")
    private String sceneUnitId;

    @Schema(title = "项目名")
    private String projectName;

    @Schema(title = "场景单元内容文件")
    private SceneUnitDto sceneUnit;
}
