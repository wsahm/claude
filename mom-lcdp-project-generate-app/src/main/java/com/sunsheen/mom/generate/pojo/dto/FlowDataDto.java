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

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FlowDataDto {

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
