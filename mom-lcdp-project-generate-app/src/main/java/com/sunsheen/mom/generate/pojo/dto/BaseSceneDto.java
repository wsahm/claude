package com.sunsheen.mom.generate.pojo.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseSceneDto {

    @Schema(title = "数据对象", description = "key为具体的节点ID")
    @JSONField(name = "flow_data")
    private Map<String, FlowDataDto> flowData;

}
