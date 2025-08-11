package com.sunsheen.mom.${package-name}.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvokeDataComponentDto {
    private String dataId;
    private Object data;

    public InvokeDataComponentDto(String dataId) {
        this.dataId = dataId;
    }
}
