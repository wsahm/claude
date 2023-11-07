package com.sunsheen.mom.generate.pojo.dto.project;

import com.alibaba.fastjson2.annotation.JSONField;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSceneDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneUnitDto extends BaseSceneDto {

    @Schema(title = "文件名称", description = "物质编码")
    private String name;

    @Schema(title = "中文名称")
    @JSONField(name = "as_name")
    private String asName;

    @Schema(title = "场景描述")
    private String describe;

    @Schema(title = "工作流数据")
    private Map<String, Object> flow;
}
