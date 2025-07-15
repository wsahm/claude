package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.common.pojo.enums.PageModeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageAddDto extends AddDto {
    @Schema(title = "创建人")
    private PageModeEnums mode;
}
