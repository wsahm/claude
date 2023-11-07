package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.dto.project.BaseSceneDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneDto extends BaseSceneDto {

    @Schema(title = "文件名称", description = "物质编码")
    private String code;

    @Schema(title = "中文名称")
    private String name;

    @Schema(title = "场景描述")
    private String describe;

    @Schema(title = "主业务对象的属性")
    private Map<String, Object> arguments;

    @Schema(title = "关联业务域对象")
    private List<Map<String, Object>> associateDomain;

    @Schema(title = "前置场景")
    private Map<String, Object> preScene;

    @Schema(title = "主业务域")
    private Map<String, Object> mainBizDomain;

    @Schema(title = "工作流")
    private Map<String, Object> flow;

    @Schema(title = "主业务对象")
    private Map<String, Object> mainBizObject;

    @Schema(title = "场景中含盖的对象数据")
    private Map<String, Object> objectData;

}
