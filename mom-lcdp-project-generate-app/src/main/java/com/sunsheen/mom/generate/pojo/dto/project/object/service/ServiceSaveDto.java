package com.sunsheen.mom.generate.pojo.dto.project.object.service;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceSaveDto {

    @Schema(title = "原来的物资编码,如果是新增则为null")
    private String parentCode;

    @Schema(title = "原来的物资编码,如果是新增则为null")
    private String code;

    @Schema(title = "工程名字")
    private String projectName;

    @Schema(title = "内部接口详细信息")
    private ServiceDto service;
}
