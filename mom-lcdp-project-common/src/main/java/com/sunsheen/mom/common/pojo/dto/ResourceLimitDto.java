package com.sunsheen.mom.common.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResourceLimitDto extends BaseLimitDto {

    private String id;

    private String code;

    private String name;

    private String type;

    private String industryId = "2";

}
