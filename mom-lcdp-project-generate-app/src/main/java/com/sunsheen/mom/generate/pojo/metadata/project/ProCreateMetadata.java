package com.sunsheen.mom.generate.pojo.metadata.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * pro端创建工程实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProCreateMetadata extends BaseMetadata {

    @Schema(description = "项目类型")
    private String type;

}
