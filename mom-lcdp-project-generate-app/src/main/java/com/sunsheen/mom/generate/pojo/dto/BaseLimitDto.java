package com.sunsheen.mom.generate.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BaseLimitDto {

    @Schema(description = "排序字段")
    private String order;

    @Schema(description = "正序还是倒序", allowableValues = {"asc", "desc"})
    private String sort;

    @Schema(description = "当前页")
    private Integer page;

    @Schema(description = "页大小")
    private Integer limit;
}
