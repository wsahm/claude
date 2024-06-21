package com.sunsheen.mom.generate.pojo.dto;

import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PageConditionDto extends BaseLimitDto {

    @Schema(title = "服务名称,可为null")
    private String name;

    @Schema(title = "服务编码,可为null")
    private String code;

    @Schema(title = "服务状态,可为null")
    private String isPub;

    @Schema(title = "服务类型编码,可为null")
    private String typeCode;

}
