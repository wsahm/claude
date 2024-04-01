package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneUnitDto {

    @Schema(title = "来源")
    private String original;

    @Schema(title = "物质编码")
    private String code;

    @Schema(title = "中文名称")
    private String name;

    @Schema(title = "场景单元描述")
    private String describe;

    @Schema(title = "工作流数据")
    private Map<String, Object> flow;

    @Schema(title = "主业务对象")
    private Map<String, Object> mainBizObject;

    @Schema(title = "工作流数据")
    private Map<String, FlowDataDto> flowData;
}
