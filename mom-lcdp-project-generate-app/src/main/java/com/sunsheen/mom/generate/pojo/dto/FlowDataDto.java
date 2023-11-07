package com.sunsheen.mom.generate.pojo.dto;

import com.sunsheen.mom.generate.pojo.dto.project.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.role.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceDto;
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

    @Schema(title = "服务接口")
    private List<ServiceDto> Service;

    public <T> List<T> getFlowData(Class<T> clazz) {
        if (clazz.equals(RoleDto.class)) {
            return (List<T>) this.role;
        } else if (clazz.equals(DataDto.class)) {
            return (List<T>) this.data;
        } else if (clazz.equals(ServiceDto.class)) {
            return (List<T>) this.Service;
        } else {
            throw new IllegalArgumentException("Invalid class type provided.");
        }
    }
}
