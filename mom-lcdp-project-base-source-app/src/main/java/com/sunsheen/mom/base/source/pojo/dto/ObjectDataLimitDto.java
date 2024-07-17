package com.sunsheen.mom.base.source.pojo.dto;

import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ObjectDataLimitDto extends BaseLimitDto {

    private String name;

    private String type;

}
