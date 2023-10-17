package com.sunsheen.mom.generate.pojo.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceDto;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleDto;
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
        private List<RoleDto> role;

        @Schema(title = "数据对象")
        private List<DataDto> data;

        @Schema(title = "内部接口")
        @JSONField(name = "in_service")
        private List<InServiceDto> inService;

        @Schema(title = "外部接口")
        @JSONField(name = "out_service")
        private List<OutServiceDto> outService;

        public <T> List<T> getFlowData(Class<T> clazz) {
            if (clazz.equals(RoleDto.class)) {
                return (List<T>) this.role;
            } else if (clazz.equals(DataDto.class)) {
                return (List<T>) this.data;
            } else if (clazz.equals(InServiceDto.class)) {
                return (List<T>) this.inService;
            } else if (clazz.equals(OutServiceDto.class)) {
                return (List<T>) this.outService;
            } else {
                throw new IllegalArgumentException("Invalid class type provided.");
            }
        }
    }
}
