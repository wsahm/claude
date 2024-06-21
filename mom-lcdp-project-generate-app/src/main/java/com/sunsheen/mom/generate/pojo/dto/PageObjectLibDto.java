package com.sunsheen.mom.generate.pojo.dto;

import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PageObjectLibDto extends BaseLimitDto {

    @Schema(title = "对象库类型,可为null", allowableValues = {"role", "devc", "metr", "meth", "envr"})
    private String type;
}
