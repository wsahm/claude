package com.sunsheen.mom.generate.pojo.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneDto {

    @Schema(title = "文件名称", description = "物质编码")
    private String name;

    @Schema(title = "中文名称")
    @JSONField(name = "as_name")
    private String asName;

    @Schema(title = "场景描述")
    private String describe;

    @Schema(title = "主业务对象的属性")
    private Map<String, Object> arguments;

    @Schema(title = "前置场景")
    @JSONField(name = "pre_scene")
    private Map<String, Object> preScene;

    @Schema(title = "主业务域")
    @JSONField(name = "biz_domain")
    private Map<String, Object> bizDomain;

    @Schema(title = "业务对象")
    private Map<String, Object> object;

    @Schema(title = "关联业务域对象")
    @JSONField(name = "associate_domain")
    private List<Map<String, Object>> associateDomain;

    @Schema(title = "工作流数据")
    private Map<String, Object> flow;

    @Schema(title = "数据对象", description = "key为具体的节点ID")
    @JSONField(name = "flow_data")
    private Map<String, FlowDataDto> flowData;

}
