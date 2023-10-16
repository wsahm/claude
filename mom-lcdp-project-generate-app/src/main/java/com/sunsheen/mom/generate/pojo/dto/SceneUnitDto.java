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
public class SceneUnitDto {

    @Schema(title = "文件名称", description = "物质编码")
    private String name;

    @Schema(title = "中文名称")
    @JSONField(name = "as_name")
    private String asName;

    @Schema(title = "主业务域")
    @JSONField(name = "biz_domain")
    private String bizDomain;

    @Schema(title = "业务对象")
    private String object;

    @Schema(title = "关联业务域对象")
    @JSONField(name = "associate_domain")
    private String associateDomain;

    @Schema(title = "场景描述")
    private String describe;

    @Schema(title = "工作流数据")
    private String flow;

    @Schema(title = "数据对象", description = "key为具体的节点ID")
    @JSONField(name = "flow_data")
    private Map<String, FlowData> flowData;

    @Data
    public static class FlowData {

        @Schema(title = "角色")
        private List<Role> role;

        @Schema(title = "数据对象")
        private List<ObjectData> data;

        @Schema(title = "内部接口")
        @JSONField(name = "in_service")
        private List<ObjectData> inService;

        @Schema(title = "外部接口")
        @JSONField(name = "out_service")
        private List<ObjectData> outService;

    }

    @Data
    public static class Role {
        
        private String title;

        private String key;

        private String type;

        @JSONField(name = "data_type")
        private String dataType;

        private String values;
    }

    @Data
    public static class ObjectData {

        private String title;

        private String key;

        @JSONField(name = "data_type")
        private String dataType;

        private String values;
    }
}
