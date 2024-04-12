package com.sunsheen.mom.generate.pojo.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class CopyTargetDto {

    @Schema(title = "复制到的目标场景的物质编码")
    private String sceneCode;

    @Schema(title = "复制到的目标场景单元的物质编码")
    private String unitCode;
}
