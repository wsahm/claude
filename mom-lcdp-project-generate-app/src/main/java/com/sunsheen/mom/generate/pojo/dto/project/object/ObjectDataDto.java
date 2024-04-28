package com.sunsheen.mom.generate.pojo.dto.project.object;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class ObjectDataDto {

    @Schema(title = "内外部接口")
    private List<ServiceDto.ServiceContent> service;

    @Schema(title = "内外部接口")
    private List<RoleDto.RoleContent> role;

    @Schema(title = "内外部接口")
    private List<DataDto.DataContent> data;
}
