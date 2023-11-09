package com.sunsheen.mom.generate.pojo.dto;

import com.sunsheen.mom.generate.pojo.dto.project.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.role.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public class FlowDataDto {

    @Schema(title = "角色")
    private List<RoleDto> role;

    @Schema(title = "数据对象")
    private List<DataDto> data;

    @Schema(title = "服务接口")
    private List<ServiceDto> Service;

    public FlowDataDto() {
        role = new ArrayList<>();
        data = new ArrayList<>();
        Service = new ArrayList<>();
    }
}
