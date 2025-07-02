package com.sunsheen.mom.base.source.pojo.dto;

import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectReferenceRecordLimitDto extends BaseLimitDto {
    @Schema(title = "资源id")
    private String resourceId;
}
