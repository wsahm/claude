package com.sunsheen.mom.${package-name}.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PmInstanceDto {
    private String id;
    private String key;
    /**
     * 流程变量
     */
    private Object variables;
    private Integer skip = 1;
}
